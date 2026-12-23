package com.jasonlee.gcalculatorcurrency

import android.util.Log
import io.github.libxposed.api.XposedInterface
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.query.FindMethod
import org.luckypray.dexkit.query.matchers.MethodMatcher
import org.luckypray.dexkit.wrap.DexMethod
import java.io.File
import java.util.Properties

/**
 * GCalculator Currency (libxposed API 102)
 *
 * Force-enables Google Calculator 10.0+ Unit & Currency Conversion ("Rosetta")
 * by overriding the two server-side Phenotype feature flags under
 * `com.google.android.calculator.device`:
 * - Flag "45810769": Enables Unit Conversion (Rosetta) mode
 * - Flag "45810770": Enables Currency Conversion inside Unit Conversion
 *
 * Uses DexKit to dynamically locate the obfuscated flag getter methods by their
 * stable Phenotype flag IDs and caches the resolved descriptors per APK build.
 */
class GCalculatorCurrencyModule : XposedModule() {

    companion object {
        private const val TAG = "GCalculatorCurrency"
        private const val TARGET_PACKAGE = "com.google.android.calculator"

        private const val FLAG_ROSETTA_UNIT_CONVERSION = "45810769"
        private const val FLAG_CURRENCY_CONVERSION = "45810770"

        private const val CACHE_FILE_NAME = "gcalc_currency_hooks.properties"
        private const val KEY_APK_STAMP = "apk_stamp"
        private const val KEY_UNIT_METHOD = "unit_conversion_method"
        private const val KEY_CURRENCY_METHOD = "currency_conversion_method"
    }

    override fun onPackageReady(param: PackageReadyParam) {
        if (param.packageName != TARGET_PACKAGE) return
        if (!param.isFirstPackage) return

        val appInfo = param.applicationInfo
        val apkPath = appInfo.sourceDir
        val classLoader = param.classLoader

        log(Log.INFO, TAG, "Loaded in $TARGET_PACKAGE (framework=$frameworkName $frameworkVersion, api=$apiVersion)")

        val resolved = resolveFlagMethods(apkPath, appInfo.dataDir)
        if (resolved.isEmpty()) {
            log(Log.ERROR, TAG, "Failed to locate Phenotype flag methods in $apkPath")
            return
        }

        for ((flagId, descriptor) in resolved) {
            try {
                val method = DexMethod(descriptor).getMethodInstance(classLoader)
                hook(method)
                    .setId("flag_$flagId")
                    .setExceptionMode(XposedInterface.ExceptionMode.PROTECTIVE)
                    .intercept { true }
                log(Log.INFO, TAG, "Hooked flag $flagId -> $descriptor (forced true)")
            } catch (t: Throwable) {
                log(Log.ERROR, TAG, "Failed to hook flag $flagId ($descriptor)", t)
            }
        }
    }

    private fun resolveFlagMethods(apkPath: String, dataDir: String): Map<String, String> {
        val apkFile = File(apkPath)
        val apkStamp = "${apkFile.lastModified()}_${apkFile.length()}"
        val cacheFile = File(File(dataDir, "cache"), CACHE_FILE_NAME)

        // Try cache first so subsequent cold starts skip DexKit scanning
        readCache(cacheFile, apkStamp)?.let { cached ->
            Log.d(TAG, "Loaded cached hook targets for stamp=$apkStamp")
            return cached
        }

        val result = linkedMapOf<String, String>()
        try {
            System.loadLibrary("dexkit")
            DexKitBridge.create(apkPath).use { bridge ->
                findBooleanFlagMethod(bridge, FLAG_ROSETTA_UNIT_CONVERSION)?.let {
                    result[FLAG_ROSETTA_UNIT_CONVERSION] = it
                }
                findBooleanFlagMethod(bridge, FLAG_CURRENCY_CONVERSION)?.let {
                    result[FLAG_CURRENCY_CONVERSION] = it
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "DexKit scan failed for $apkPath", t)
        }

        if (result.size == 2) {
            writeCache(cacheFile, apkStamp, result)
        }
        return result
    }

    private fun findBooleanFlagMethod(bridge: DexKitBridge, flagId: String): String? {
        val matches = bridge.findMethod(
            FindMethod.create().matcher(
                MethodMatcher.create()
                    .returnType(Boolean::class.javaPrimitiveType!!)
                    .paramCount(0)
                    .usingStrings(flagId)
            )
        )
        if (matches.isEmpty()) {
            Log.w(TAG, "No boolean() method found referencing flag $flagId")
            return null
        }
        val chosen = matches.first().descriptor
        Log.i(TAG, "DexKit resolved flag $flagId -> $chosen (matches=${matches.size})")
        return chosen
    }

    private fun readCache(cacheFile: File, expectedStamp: String): Map<String, String>? {
        if (!cacheFile.isFile) return null
        return try {
            val props = Properties()
            cacheFile.inputStream().use { props.load(it) }
            if (props.getProperty(KEY_APK_STAMP) != expectedStamp) return null
            val unitMethod = props.getProperty(KEY_UNIT_METHOD) ?: return null
            val currencyMethod = props.getProperty(KEY_CURRENCY_METHOD) ?: return null
            linkedMapOf(
                FLAG_ROSETTA_UNIT_CONVERSION to unitMethod,
                FLAG_CURRENCY_CONVERSION to currencyMethod
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to read cache", t)
            null
        }
    }

    private fun writeCache(cacheFile: File, apkStamp: String, resolved: Map<String, String>) {
        try {
            cacheFile.parentFile?.mkdirs()
            val props = Properties().apply {
                setProperty(KEY_APK_STAMP, apkStamp)
                setProperty(KEY_UNIT_METHOD, resolved[FLAG_ROSETTA_UNIT_CONVERSION] ?: "")
                setProperty(KEY_CURRENCY_METHOD, resolved[FLAG_CURRENCY_CONVERSION] ?: "")
            }
            cacheFile.outputStream().use { props.store(it, "GCalculatorCurrency DexKit cache") }
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to write cache", t)
        }
    }
}
