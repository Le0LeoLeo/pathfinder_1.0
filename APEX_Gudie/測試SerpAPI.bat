@echo off
chcp 65001 >nul
echo ========================================
echo 測試 SerpAPI 新聞功能
echo ========================================
echo.

adb logcat -c
echo 正在啟動應用並觸發新聞加載...
adb shell am start -n com.youthcareerguide.app/.MainActivity
timeout /t 3 /nobreak >nul

echo.
echo 查看新聞加載日誌（按 Ctrl+C 停止）：
echo ========================================
adb logcat -s SerpApiNewsService:D UniversityNewsService:D CachedUniversityNewsService:D CachedNewsProvider:D

pause

Executing tasks: [:app:assembleDebug] in project D:\APP_CPA\主介面

Configuration on demand is an incubating feature.

> Configure project :app
AGPBI: {"kind":"warning","text":"The option setting 'android.overridePathCheck=true' is experimental.\nThe current default is 'false'.","sources":[{}]}

> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :feature:home:preBuild UP-TO-DATE
> Task :feature:interview:preBuild UP-TO-DATE
> Task :feature:ai_assistant:preBuild UP-TO-DATE
> Task :feature:resume:preBuild UP-TO-DATE
> Task :feature:auth:preBuild UP-TO-DATE
> Task :core:network:preBuild UP-TO-DATE
> Task :feature:assessment:preBuild UP-TO-DATE
> Task :core:ui:preBuild UP-TO-DATE
> Task :feature:ai_assistant:preDebugBuild UP-TO-DATE
> Task :feature:auth:preDebugBuild UP-TO-DATE
> Task :core:network:preDebugBuild UP-TO-DATE
> Task :feature:interview:preDebugBuild UP-TO-DATE
> Task :core:navigation:preBuild UP-TO-DATE
> Task :feature:assessment:preDebugBuild UP-TO-DATE
> Task :core:navigation:preDebugBuild UP-TO-DATE
> Task :core:data:preBuild UP-TO-DATE
> Task :core:network:generateDebugResValues UP-TO-DATE
> Task :feature:home:preDebugBuild UP-TO-DATE
> Task :feature:ai_assistant:generateDebugResValues UP-TO-DATE
> Task :core:navigation:generateDebugResValues UP-TO-DATE
> Task :feature:auth:generateDebugResValues UP-TO-DATE
> Task :feature:ai_assistant:generateDebugResources UP-TO-DATE
> Task :core:data:preDebugBuild UP-TO-DATE
> Task :feature:home:generateDebugResValues UP-TO-DATE
> Task :core:ui:preDebugBuild UP-TO-DATE
> Task :core:navigation:generateDebugResources UP-TO-DATE
> Task :feature:auth:generateDebugResources UP-TO-DATE
> Task :core:data:generateDebugResValues UP-TO-DATE
> Task :feature:interview:generateDebugResValues UP-TO-DATE
> Task :feature:assessment:generateDebugResValues UP-TO-DATE
> Task :core:network:generateDebugResources UP-TO-DATE
> Task :core:ui:generateDebugResValues UP-TO-DATE
> Task :feature:home:generateDebugResources UP-TO-DATE
> Task :core:data:generateDebugResources UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :feature:assessment:generateDebugResources UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors
> Task :feature:interview:generateDebugResources UP-TO-DATE
> Task :core:ui:generateDebugResources UP-TO-DATE
> Task :feature:auth:packageDebugResources UP-TO-DATE
> Task :core:navigation:packageDebugResources UP-TO-DATE
> Task :core:network:packageDebugResources UP-TO-DATE
> Task :core:common:preBuild UP-TO-DATE
> Task :core:common:preDebugBuild UP-TO-DATE
> Task :feature:university:preBuild UP-TO-DATE
> Task :feature:resume:preDebugBuild UP-TO-DATE
> Task :core:common:generateDebugResValues UP-TO-DATE
> Task :core:data:packageDebugResources UP-TO-DATE
> Task :feature:assessment:packageDebugResources UP-TO-DATE
> Task :feature:settings:preBuild UP-TO-DATE
> Task :core:common:generateDebugResources UP-TO-DATE
> Task :feature:ai_assistant:packageDebugResources UP-TO-DATE
> Task :feature:resume:generateDebugResValues UP-TO-DATE
> Task :feature:resume:generateDebugResources UP-TO-DATE
> Task :feature:settings:preDebugBuild UP-TO-DATE
> Task :feature:university:preDebugBuild UP-TO-DATE
> Task :feature:university:generateDebugResValues UP-TO-DATE
> Task :feature:settings:generateDebugResValues UP-TO-DATE
> Task :feature:university:generateDebugResources UP-TO-DATE
> Task :feature:settings:generateDebugResources UP-TO-DATE
> Task :core:navigation:parseDebugLocalResources UP-TO-DATE
> Task :feature:interview:packageDebugResources UP-TO-DATE
> Task :feature:university:packageDebugResources UP-TO-DATE
> Task :feature:resume:packageDebugResources UP-TO-DATE
> Task :core:navigation:generateDebugRFile UP-TO-DATE
> Task :core:ui:packageDebugResources UP-TO-DATE
> Task :feature:settings:packageDebugResources UP-TO-DATE
> Task :core:common:packageDebugResources UP-TO-DATE
> Task :feature:home:packageDebugResources UP-TO-DATE
> Task :core:data:parseDebugLocalResources UP-TO-DATE
> Task :core:data:generateDebugRFile UP-TO-DATE
> Task :core:network:parseDebugLocalResources UP-TO-DATE
> Task :core:network:generateDebugRFile UP-TO-DATE
> Task :core:data:writeDebugAarMetadata UP-TO-DATE
> Task :core:navigation:writeDebugAarMetadata UP-TO-DATE
> Task :core:network:writeDebugAarMetadata UP-TO-DATE
> Task :core:data:extractDeepLinksDebug UP-TO-DATE
> Task :core:data:processDebugManifest UP-TO-DATE
> Task :core:common:parseDebugLocalResources UP-TO-DATE
> Task :core:navigation:extractDeepLinksDebug UP-TO-DATE
> Task :core:common:generateDebugRFile UP-TO-DATE
> Task :core:navigation:processDebugManifest UP-TO-DATE
> Task :core:common:writeDebugAarMetadata UP-TO-DATE
> Task :core:network:extractDeepLinksDebug UP-TO-DATE
> Task :core:common:extractDeepLinksDebug UP-TO-DATE
> Task :core:network:processDebugManifest UP-TO-DATE
> Task :core:common:processDebugManifest UP-TO-DATE
> Task :core:common:compileDebugLibraryResources UP-TO-DATE
> Task :core:data:compileDebugLibraryResources UP-TO-DATE
> Task :core:navigation:compileDebugLibraryResources UP-TO-DATE
> Task :core:network:compileDebugLibraryResources UP-TO-DATE
> Task :core:common:checkKotlinGradlePluginConfigurationErrors
> Task :core:data:checkKotlinGradlePluginConfigurationErrors
> Task :core:network:checkKotlinGradlePluginConfigurationErrors
> Task :feature:assessment:parseDebugLocalResources UP-TO-DATE
> Task :feature:assessment:generateDebugRFile UP-TO-DATE
> Task :feature:assessment:writeDebugAarMetadata UP-TO-DATE
> Task :feature:assessment:extractDeepLinksDebug UP-TO-DATE
> Task :feature:assessment:processDebugManifest UP-TO-DATE
> Task :feature:assessment:compileDebugLibraryResources UP-TO-DATE
> Task :core:data:javaPreCompileDebug UP-TO-DATE
> Task :core:navigation:checkKotlinGradlePluginConfigurationErrors
> Task :core:navigation:javaPreCompileDebug UP-TO-DATE
> Task :feature:assessment:checkKotlinGradlePluginConfigurationErrors
> Task :core:common:compileDebugKotlin UP-TO-DATE
> Task :feature:assessment:javaPreCompileDebug UP-TO-DATE
> Task :core:data:mergeDebugShaders UP-TO-DATE
> Task :core:data:compileDebugShaders NO-SOURCE
> Task :core:data:generateDebugAssets UP-TO-DATE
> Task :core:data:packageDebugAssets UP-TO-DATE
> Task :core:navigation:mergeDebugShaders UP-TO-DATE
> Task :core:navigation:compileDebugShaders NO-SOURCE
> Task :core:navigation:generateDebugAssets UP-TO-DATE
> Task :core:navigation:packageDebugAssets UP-TO-DATE
> Task :feature:assessment:mergeDebugShaders UP-TO-DATE
> Task :core:common:javaPreCompileDebug UP-TO-DATE
> Task :feature:assessment:compileDebugShaders NO-SOURCE
> Task :feature:assessment:generateDebugAssets UP-TO-DATE
> Task :feature:assessment:packageDebugAssets UP-TO-DATE
> Task :core:data:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:data:mergeDebugNativeLibs NO-SOURCE
> Task :core:data:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:navigation:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:navigation:mergeDebugNativeLibs NO-SOURCE
> Task :core:navigation:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:common:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:assessment:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:common:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:assessment:mergeDebugNativeLibs NO-SOURCE
> Task :feature:assessment:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:common:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :core:common:mergeDebugShaders UP-TO-DATE
> Task :core:common:compileDebugShaders NO-SOURCE
> Task :core:common:generateDebugAssets UP-TO-DATE
> Task :core:common:packageDebugAssets UP-TO-DATE
> Task :core:common:processDebugJavaRes UP-TO-DATE
> Task :core:common:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :core:common:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:common:mergeDebugNativeLibs NO-SOURCE
> Task :core:common:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :feature:ai_assistant:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:university:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:interview:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:home:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :core:ui:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:settings:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:interview:parseDebugLocalResources UP-TO-DATE
> Task :core:ui:parseDebugLocalResources UP-TO-DATE
> Task :feature:university:parseDebugLocalResources UP-TO-DATE
> Task :feature:auth:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:ai_assistant:parseDebugLocalResources UP-TO-DATE
> Task :feature:home:parseDebugLocalResources UP-TO-DATE
> Task :feature:settings:parseDebugLocalResources UP-TO-DATE
> Task :feature:university:generateDebugRFile UP-TO-DATE
> Task :feature:auth:parseDebugLocalResources UP-TO-DATE
> Task :feature:resume:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :feature:university:writeDebugAarMetadata UP-TO-DATE
> Task :feature:ai_assistant:generateDebugRFile UP-TO-DATE
> Task :feature:interview:generateDebugRFile UP-TO-DATE
> Task :feature:settings:generateDebugRFile UP-TO-DATE
> Task :feature:home:generateDebugRFile UP-TO-DATE
> Task :feature:auth:generateDebugRFile UP-TO-DATE
> Task :feature:settings:writeDebugAarMetadata UP-TO-DATE
> Task :feature:ai_assistant:writeDebugAarMetadata UP-TO-DATE
> Task :feature:university:extractDeepLinksDebug UP-TO-DATE
> Task :feature:interview:writeDebugAarMetadata UP-TO-DATE
> Task :feature:home:writeDebugAarMetadata UP-TO-DATE
> Task :feature:auth:writeDebugAarMetadata UP-TO-DATE
> Task :feature:resume:parseDebugLocalResources UP-TO-DATE
> Task :feature:ai_assistant:extractDeepLinksDebug UP-TO-DATE
> Task :feature:settings:extractDeepLinksDebug UP-TO-DATE
> Task :feature:interview:extractDeepLinksDebug UP-TO-DATE
> Task :feature:university:processDebugManifest UP-TO-DATE
> Task :feature:ai_assistant:processDebugManifest UP-TO-DATE
> Task :feature:home:extractDeepLinksDebug UP-TO-DATE
> Task :feature:interview:processDebugManifest UP-TO-DATE
> Task :feature:auth:extractDeepLinksDebug UP-TO-DATE
> Task :feature:home:processDebugManifest UP-TO-DATE
> Task :feature:ai_assistant:compileDebugLibraryResources UP-TO-DATE
> Task :feature:interview:compileDebugLibraryResources UP-TO-DATE
> Task :feature:ai_assistant:checkKotlinGradlePluginConfigurationErrors
> Task :feature:university:compileDebugLibraryResources UP-TO-DATE
> Task :feature:interview:checkKotlinGradlePluginConfigurationErrors
> Task :feature:university:checkKotlinGradlePluginConfigurationErrors
> Task :feature:ai_assistant:javaPreCompileDebug UP-TO-DATE
> Task :feature:resume:generateDebugRFile UP-TO-DATE
> Task :feature:home:compileDebugLibraryResources UP-TO-DATE
> Task :feature:interview:javaPreCompileDebug UP-TO-DATE
> Task :feature:ai_assistant:mergeDebugShaders UP-TO-DATE
> Task :core:ui:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:settings:processDebugManifest UP-TO-DATE
> Task :feature:ai_assistant:compileDebugShaders NO-SOURCE
> Task :feature:ai_assistant:generateDebugAssets UP-TO-DATE
> Task :feature:resume:writeDebugAarMetadata UP-TO-DATE
> Task :feature:auth:processDebugManifest UP-TO-DATE
> Task :feature:interview:mergeDebugShaders UP-TO-DATE
> Task :feature:home:checkKotlinGradlePluginConfigurationErrors
> Task :feature:ai_assistant:packageDebugAssets UP-TO-DATE
> Task :feature:interview:compileDebugShaders NO-SOURCE
> Task :feature:interview:generateDebugAssets UP-TO-DATE
> Task :feature:settings:compileDebugLibraryResources UP-TO-DATE
> Task :feature:settings:checkKotlinGradlePluginConfigurationErrors
> Task :feature:resume:extractDeepLinksDebug UP-TO-DATE
> Task :feature:auth:compileDebugLibraryResources UP-TO-DATE
> Task :feature:ai_assistant:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:ui:generateDebugRFile UP-TO-DATE
> Task :feature:home:javaPreCompileDebug UP-TO-DATE
> Task :feature:ai_assistant:mergeDebugNativeLibs NO-SOURCE
> Task :feature:settings:javaPreCompileDebug UP-TO-DATE
> Task :feature:interview:packageDebugAssets UP-TO-DATE
> Task :core:ui:writeDebugAarMetadata UP-TO-DATE
> Task :feature:resume:processDebugManifest UP-TO-DATE
> Task :core:network:kspDebugKotlin UP-TO-DATE
> Task :core:ui:extractDeepLinksDebug UP-TO-DATE
> Task :core:ui:processDebugManifest UP-TO-DATE
> Task :core:ui:compileDebugLibraryResources UP-TO-DATE
> Task :core:ui:checkKotlinGradlePluginConfigurationErrors
> Task :feature:university:javaPreCompileDebug UP-TO-DATE
> Task :feature:ai_assistant:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:ai_assistant:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:network:compileDebugKotlin UP-TO-DATE
> Task :feature:interview:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:settings:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:auth:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:auth:checkKotlinGradlePluginConfigurationErrors
> Task :feature:auth:javaPreCompileDebug UP-TO-DATE
> Task :feature:interview:mergeDebugJniLibFolders UP-TO-DATE
> Task :feature:auth:mergeDebugShaders UP-TO-DATE
> Task :feature:settings:mergeDebugShaders UP-TO-DATE
> Task :feature:settings:compileDebugShaders NO-SOURCE
> Task :feature:settings:generateDebugAssets UP-TO-DATE
> Task :feature:interview:mergeDebugNativeLibs NO-SOURCE
> Task :feature:auth:compileDebugShaders NO-SOURCE
> Task :feature:auth:generateDebugAssets UP-TO-DATE
> Task :feature:interview:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :feature:settings:packageDebugAssets UP-TO-DATE
> Task :feature:auth:packageDebugAssets UP-TO-DATE
> Task :feature:auth:mergeDebugJniLibFolders UP-TO-DATE
> Task :feature:auth:mergeDebugNativeLibs NO-SOURCE
> Task :feature:auth:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:network:javaPreCompileDebug UP-TO-DATE
> Task :feature:resume:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :core:network:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:resume:compileDebugLibraryResources UP-TO-DATE
> Task :feature:resume:checkKotlinGradlePluginConfigurationErrors
> Task :feature:home:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :core:network:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:settings:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:network:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:university:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :feature:home:mergeDebugShaders UP-TO-DATE
> Task :feature:home:compileDebugShaders NO-SOURCE
> Task :core:network:mergeDebugShaders UP-TO-DATE
> Task :feature:home:generateDebugAssets UP-TO-DATE
> Task :feature:university:mergeDebugShaders UP-TO-DATE
> Task :feature:university:compileDebugShaders NO-SOURCE
> Task :feature:settings:mergeDebugNativeLibs NO-SOURCE
> Task :feature:university:generateDebugAssets UP-TO-DATE
> Task :feature:home:packageDebugAssets UP-TO-DATE
> Task :feature:university:packageDebugAssets UP-TO-DATE
> Task :feature:home:mergeDebugJniLibFolders UP-TO-DATE
> Task :feature:university:mergeDebugJniLibFolders UP-TO-DATE
> Task :feature:home:mergeDebugNativeLibs NO-SOURCE
> Task :core:network:compileDebugShaders NO-SOURCE
> Task :feature:settings:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :feature:home:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:network:generateDebugAssets UP-TO-DATE
> Task :core:network:packageDebugAssets UP-TO-DATE
> Task :feature:resume:javaPreCompileDebug UP-TO-DATE
> Task :core:network:processDebugJavaRes UP-TO-DATE
> Task :feature:resume:mergeDebugShaders UP-TO-DATE
> Task :core:network:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:university:mergeDebugNativeLibs NO-SOURCE
> Task :feature:resume:compileDebugShaders NO-SOURCE
> Task :feature:resume:generateDebugAssets UP-TO-DATE
> Task :feature:resume:packageDebugAssets UP-TO-DATE
> Task :feature:university:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :feature:resume:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:network:mergeDebugJniLibFolders UP-TO-DATE
> Task :feature:resume:mergeDebugNativeLibs NO-SOURCE
> Task :core:network:mergeDebugNativeLibs NO-SOURCE
> Task :feature:resume:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:network:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :app:dataBindingMergeDependencyArtifactsDebug UP-TO-DATE
> Task :app:generateDebugResValues UP-TO-DATE
> Task :core:ui:compileDebugKotlin UP-TO-DATE
> Task :core:ui:javaPreCompileDebug UP-TO-DATE
> Task :core:ui:compileDebugJavaWithJavac NO-SOURCE
> Task :core:ui:bundleLibCompileToJarDebug UP-TO-DATE
> Task :core:ui:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :core:ui:mergeDebugShaders UP-TO-DATE
> Task :core:ui:compileDebugShaders NO-SOURCE
> Task :core:ui:generateDebugAssets UP-TO-DATE
> Task :core:ui:packageDebugAssets UP-TO-DATE
> Task :core:ui:processDebugJavaRes UP-TO-DATE
> Task :core:ui:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :core:navigation:compileDebugKotlin UP-TO-DATE
> Task :core:ui:mergeDebugJniLibFolders UP-TO-DATE
> Task :core:navigation:compileDebugJavaWithJavac NO-SOURCE
> Task :core:navigation:bundleLibCompileToJarDebug UP-TO-DATE
> Task :core:ui:mergeDebugNativeLibs NO-SOURCE
> Task :core:ui:copyDebugJniLibsProjectOnly UP-TO-DATE
> Task :core:navigation:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :core:navigation:processDebugJavaRes UP-TO-DATE
> Task :core:navigation:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :app:generateDebugResources
> Task :app:processDebugGoogleServices UP-TO-DATE
> Task :core:data:kspDebugKotlin UP-TO-DATE
> Task :core:data:compileDebugKotlin UP-TO-DATE
> Task :core:data:compileDebugJavaWithJavac UP-TO-DATE
> Task :core:data:transformDebugClassesWithAsm UP-TO-DATE
> Task :core:data:bundleLibCompileToJarDebug UP-TO-DATE
> Task :core:data:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:interview:compileDebugKotlin NO-SOURCE
> Task :feature:ai_assistant:compileDebugKotlin NO-SOURCE
> Task :feature:interview:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:interview:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:ai_assistant:compileDebugJavaWithJavac NO-SOURCE
> Task :core:data:processDebugJavaRes UP-TO-DATE
> Task :feature:interview:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:interview:processDebugJavaRes NO-SOURCE
> Task :feature:ai_assistant:bundleLibCompileToJarDebug UP-TO-DATE
> Task :core:data:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:interview:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:ai_assistant:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:ai_assistant:processDebugJavaRes NO-SOURCE
> Task :feature:settings:compileDebugKotlin UP-TO-DATE
> Task :feature:ai_assistant:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:settings:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:auth:compileDebugKotlin UP-TO-DATE
> Task :feature:home:compileDebugKotlin UP-TO-DATE
> Task :feature:settings:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:auth:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:settings:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:auth:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:auth:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:home:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:settings:processDebugJavaRes UP-TO-DATE
> Task :feature:home:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:settings:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:home:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:auth:processDebugJavaRes UP-TO-DATE
> Task :feature:home:processDebugJavaRes UP-TO-DATE
> Task :feature:auth:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:home:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:university:kspDebugKotlin UP-TO-DATE
> Task :feature:university:compileDebugKotlin UP-TO-DATE
> Task :feature:university:compileDebugJavaWithJavac UP-TO-DATE
> Task :feature:university:transformDebugClassesWithAsm UP-TO-DATE
> Task :feature:university:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:university:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:assessment:kspDebugKotlin UP-TO-DATE
> Task :feature:university:processDebugJavaRes UP-TO-DATE
> Task :feature:university:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:assessment:compileDebugKotlin UP-TO-DATE
> Task :feature:assessment:compileDebugJavaWithJavac NO-SOURCE
> Task :feature:resume:kspDebugKotlin UP-TO-DATE
> Task :feature:assessment:transformDebugClassesWithAsm UP-TO-DATE
> Task :feature:assessment:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:assessment:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:assessment:processDebugJavaRes UP-TO-DATE
> Task :feature:assessment:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :feature:resume:compileDebugKotlin UP-TO-DATE
> Task :feature:resume:compileDebugJavaWithJavac UP-TO-DATE
> Task :feature:resume:transformDebugClassesWithAsm UP-TO-DATE
> Task :feature:resume:bundleLibCompileToJarDebug UP-TO-DATE
> Task :feature:resume:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :feature:resume:processDebugJavaRes UP-TO-DATE
> Task :feature:resume:bundleLibRuntimeToDirDebug UP-TO-DATE
> Task :app:packageDebugResources
> Task :app:dataBindingTriggerDebug UP-TO-DATE
> Task :app:generateDebugBuildConfig UP-TO-DATE
> Task :app:checkDebugAarMetadata UP-TO-DATE
> Task :app:mapDebugSourceSetPaths
> Task :app:createDebugCompatibleScreenManifests UP-TO-DATE
> Task :app:extractDeepLinksDebug UP-TO-DATE
> Task :app:processDebugMainManifest UP-TO-DATE
> Task :app:processDebugManifest UP-TO-DATE
> Task :app:processDebugManifestForPackage UP-TO-DATE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:mergeDebugShaders UP-TO-DATE
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets UP-TO-DATE
> Task :app:compressDebugAssets UP-TO-DATE
> Task :app:checkDebugDuplicateClasses UP-TO-DATE
> Task :app:desugarDebugFileDependencies UP-TO-DATE
> Task :app:mergeExtDexDebug UP-TO-DATE
> Task :app:mergeLibDexDebug UP-TO-DATE
> Task :app:mergeDebugJniLibFolders UP-TO-DATE
> Task :app:parseDebugLocalResources
> Task :app:mergeDebugNativeLibs UP-TO-DATE
> Task :app:stripDebugDebugSymbols UP-TO-DATE
> Task :app:validateSigningDebug UP-TO-DATE
> Task :app:writeDebugAppMetadata UP-TO-DATE
> Task :app:writeDebugSigningConfigVersions UP-TO-DATE
> Task :app:mergeDebugResources
> Task :app:dataBindingGenBaseClassesDebug UP-TO-DATE
> Task :app:processDebugResources
> Task :app:kspDebugKotlin

> Task :app:compileDebugKotlin
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:290:28 Unresolved reference: lifecycleScope
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:291:47 Suspend function 'getCertificateById' should be called only from a coroutine or another suspend function
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:333:28 Unresolved reference: lifecycleScope
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:334:41 Suspend function 'getAwardById' should be called only from a coroutine or another suspend function
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:378:28 Unresolved reference: lifecycleScope
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:379:45 Suspend function 'getVolunteerRecordById' should be called only from a coroutine or another suspend function
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:424:28 Unresolved reference: lifecycleScope
e: file:///D:/APP_CPA/主介面/app/src/main/java/com/youthcareerguide/app/ui/resume/DataManagementActivity.kt:425:47 Suspend function 'getGradeReportById' should be called only from a coroutine or another suspend function

> Task :app:compileDebugKotlin FAILED

FAILURE: Build failed with an exception.

* What went wrong:
Execution failed for task ':app:compileDebugKotlin'.
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
   > Compilation error. See log for more details

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugKotlin'.
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.lambda$executeIfValid$1(ExecuteActionsTaskExecuter.java:130)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:293)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:128)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:116)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
	at org.gradle.api.internal.tasks.execution.SkipTaskWithNoActionsExecuter.execute(SkipTaskWithNoActionsExecuter.java:57)
	at org.gradle.api.internal.tasks.execution.SkipOnlyIfTaskExecuter.execute(SkipOnlyIfTaskExecuter.java:74)
	at org.gradle.api.internal.tasks.execution.CatchExceptionTaskExecuter.execute(CatchExceptionTaskExecuter.java:36)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.executeTask(EventFiringTaskExecuter.java:77)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:55)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:209)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:204)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:66)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:166)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:53)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter.execute(EventFiringTaskExecuter.java:52)
	at org.gradle.execution.plan.LocalTaskNodeExecutor.execute(LocalTaskNodeExecutor.java:42)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:331)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:318)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.lambda$execute$0(DefaultTaskExecutionGraph.java:314)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:314)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:303)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:459)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:376)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:48)
Caused by: org.gradle.workers.internal.DefaultWorkerExecutor$WorkExecutionException: A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
	at org.gradle.workers.internal.DefaultWorkerExecutor$WorkItemExecution.waitForCompletion(DefaultWorkerExecutor.java:287)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.lambda$waitForItemsAndGatherFailures$2(DefaultAsyncWorkTracker.java:130)
	at org.gradle.internal.Factories$1.create(Factories.java:31)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:339)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLocks(DefaultWorkerLeaseService.java:322)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withoutLock(DefaultWorkerLeaseService.java:327)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForItemsAndGatherFailures(DefaultAsyncWorkTracker.java:126)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForItemsAndGatherFailures(DefaultAsyncWorkTracker.java:92)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForAll(DefaultAsyncWorkTracker.java:78)
	at org.gradle.internal.work.DefaultAsyncWorkTracker.waitForCompletion(DefaultAsyncWorkTracker.java:66)
	at org.gradle.api.internal.tasks.execution.TaskExecution$3.run(TaskExecution.java:252)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:29)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$1.execute(DefaultBuildOperationRunner.java:26)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:66)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:166)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.run(DefaultBuildOperationRunner.java:47)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeAction(TaskExecution.java:229)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeActions(TaskExecution.java:212)
	at org.gradle.api.internal.tasks.execution.TaskExecution.executeWithPreviousOutputFiles(TaskExecution.java:195)
	at org.gradle.api.internal.tasks.execution.TaskExecution.execute(TaskExecution.java:162)
	at org.gradle.internal.execution.steps.ExecuteStep.executeInternal(ExecuteStep.java:105)
	at org.gradle.internal.execution.steps.ExecuteStep.access$000(ExecuteStep.java:44)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:59)
	at org.gradle.internal.execution.steps.ExecuteStep$1.call(ExecuteStep.java:56)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:209)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:204)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:66)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:166)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:53)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:56)
	at org.gradle.internal.execution.steps.ExecuteStep.execute(ExecuteStep.java:44)
	at org.gradle.internal.execution.steps.CancelExecutionStep.execute(CancelExecutionStep.java:42)
	at org.gradle.internal.execution.steps.TimeoutStep.executeWithoutTimeout(TimeoutStep.java:75)
	at org.gradle.internal.execution.steps.TimeoutStep.execute(TimeoutStep.java:55)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:50)
	at org.gradle.internal.execution.steps.PreCreateOutputParentsStep.execute(PreCreateOutputParentsStep.java:28)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.execute(RemovePreviousOutputsStep.java:67)
	at org.gradle.internal.execution.steps.RemovePreviousOutputsStep.execute(RemovePreviousOutputsStep.java:37)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:61)
	at org.gradle.internal.execution.steps.BroadcastChangingOutputsStep.execute(BroadcastChangingOutputsStep.java:26)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:69)
	at org.gradle.internal.execution.steps.CaptureOutputsAfterExecutionStep.execute(CaptureOutputsAfterExecutionStep.java:46)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.execute(ResolveInputChangesStep.java:40)
	at org.gradle.internal.execution.steps.ResolveInputChangesStep.execute(ResolveInputChangesStep.java:29)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithoutCache(BuildCacheStep.java:189)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeAndStoreInCache(BuildCacheStep.java:145)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$4(BuildCacheStep.java:101)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$executeWithCache$5(BuildCacheStep.java:101)
	at org.gradle.internal.Try$Success.map(Try.java:175)
	at org.gradle.internal.execution.steps.BuildCacheStep.executeWithCache(BuildCacheStep.java:85)
	at org.gradle.internal.execution.steps.BuildCacheStep.lambda$execute$0(BuildCacheStep.java:74)
	at org.gradle.internal.Either$Left.fold(Either.java:115)
	at org.gradle.internal.execution.caching.CachingState.fold(CachingState.java:62)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:73)
	at org.gradle.internal.execution.steps.BuildCacheStep.execute(BuildCacheStep.java:48)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.execute(StoreExecutionStateStep.java:46)
	at org.gradle.internal.execution.steps.StoreExecutionStateStep.execute(StoreExecutionStateStep.java:35)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.executeBecause(SkipUpToDateStep.java:75)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.lambda$execute$2(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:53)
	at org.gradle.internal.execution.steps.SkipUpToDateStep.execute(SkipUpToDateStep.java:35)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:37)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsFinishedStep.execute(MarkSnapshottingInputsFinishedStep.java:27)
	at org.gradle.internal.execution.steps.ResolveIncrementalCachingStateStep.executeDelegate(ResolveIncrementalCachingStateStep.java:49)
	at org.gradle.internal.execution.steps.ResolveIncrementalCachingStateStep.executeDelegate(ResolveIncrementalCachingStateStep.java:27)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:71)
	at org.gradle.internal.execution.steps.AbstractResolveCachingStateStep.execute(AbstractResolveCachingStateStep.java:39)
	at org.gradle.internal.execution.steps.ResolveChangesStep.execute(ResolveChangesStep.java:65)
	at org.gradle.internal.execution.steps.ResolveChangesStep.execute(ResolveChangesStep.java:36)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:105)
	at org.gradle.internal.execution.steps.ValidateStep.execute(ValidateStep.java:54)
	at org.gradle.internal.execution.steps.AbstractCaptureStateBeforeExecutionStep.execute(AbstractCaptureStateBeforeExecutionStep.java:64)
	at org.gradle.internal.execution.steps.AbstractCaptureStateBeforeExecutionStep.execute(AbstractCaptureStateBeforeExecutionStep.java:43)
	at org.gradle.internal.execution.steps.AbstractSkipEmptyWorkStep.executeWithNonEmptySources(AbstractSkipEmptyWorkStep.java:125)
	at org.gradle.internal.execution.steps.AbstractSkipEmptyWorkStep.execute(AbstractSkipEmptyWorkStep.java:61)
	at org.gradle.internal.execution.steps.AbstractSkipEmptyWorkStep.execute(AbstractSkipEmptyWorkStep.java:36)
	at org.gradle.internal.execution.steps.legacy.MarkSnapshottingInputsStartedStep.execute(MarkSnapshottingInputsStartedStep.java:38)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.execute(LoadPreviousExecutionStateStep.java:36)
	at org.gradle.internal.execution.steps.LoadPreviousExecutionStateStep.execute(LoadPreviousExecutionStateStep.java:23)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.execute(HandleStaleOutputsStep.java:75)
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.execute(HandleStaleOutputsStep.java:41)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$execute$0(AssignMutableWorkspaceStep.java:35)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:289)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.execute(AssignMutableWorkspaceStep.java:31)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.execute(AssignMutableWorkspaceStep.java:22)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:48)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:35)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:61)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:127)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:116)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
	at org.gradle.api.internal.tasks.execution.SkipTaskWithNoActionsExecuter.execute(SkipTaskWithNoActionsExecuter.java:57)
	at org.gradle.api.internal.tasks.execution.SkipOnlyIfTaskExecuter.execute(SkipOnlyIfTaskExecuter.java:74)
	at org.gradle.api.internal.tasks.execution.CatchExceptionTaskExecuter.execute(CatchExceptionTaskExecuter.java:36)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.executeTask(EventFiringTaskExecuter.java:77)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:55)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:209)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:204)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:66)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:166)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:53)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter.execute(EventFiringTaskExecuter.java:52)
	at org.gradle.execution.plan.LocalTaskNodeExecutor.execute(LocalTaskNodeExecutor.java:42)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:331)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:318)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.lambda$execute$0(DefaultTaskExecutionGraph.java:314)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:314)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:303)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:459)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:376)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:48)
Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
	at org.jetbrains.kotlin.gradle.tasks.TasksUtilsKt.throwExceptionIfCompilationFailed(tasksUtils.kt:20)
	at org.jetbrains.kotlin.compilerRunner.GradleKotlinCompilerWork.run(GradleKotlinCompilerWork.kt:141)
	at org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction.execute(GradleCompilerRunnerWithWorkers.kt:73)
	at org.gradle.workers.internal.DefaultWorkerServer.execute(DefaultWorkerServer.java:63)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:66)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:62)
	at org.gradle.internal.classloader.ClassLoaderUtils.executeInClassloader(ClassLoaderUtils.java:100)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.lambda$execute$0(NoIsolationWorkerFactory.java:62)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:44)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:41)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:209)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:204)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:66)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:166)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:59)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:53)
	at org.gradle.workers.internal.AbstractWorker.executeWrappedInBuildOperation(AbstractWorker.java:41)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.execute(NoIsolationWorkerFactory.java:59)
	at org.gradle.workers.internal.DefaultWorkerExecutor.lambda$submitWork$0(DefaultWorkerExecutor.java:174)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runExecution(DefaultConditionalExecutionQueue.java:195)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.access$700(DefaultConditionalExecutionQueue.java:128)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner$1.run(DefaultConditionalExecutionQueue.java:170)
	at org.gradle.internal.Factories$1.create(Factories.java:31)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:267)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:131)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:136)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runBatch(DefaultConditionalExecutionQueue.java:165)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.run(DefaultConditionalExecutionQueue.java:134)
	... 2 more


Deprecated Gradle features were used in this build, making it incompatible with Gradle 9.0.

You can use '--warning-mode all' to show the individual deprecation warnings and determine if they come from your own scripts or plugins.

For more on this, please refer to https://docs.gradle.org/8.9/userguide/command_line_interface.html#sec:command_line_warnings in the Gradle documentation.

BUILD FAILED in 9s
319 actionable tasks: 22 executed, 297 up-to-date
