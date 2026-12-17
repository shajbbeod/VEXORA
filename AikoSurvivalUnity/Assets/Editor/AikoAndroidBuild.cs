#if UNITY_EDITOR
using System.IO;
using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEditor.Android;
using UnityEngine;

namespace AikoSurvival.EditorTools
{
    public static class AikoAndroidBuild
    {
        private const string ScenePath = "Assets/Scenes/SurvivalPrototype.unity";
        private const string OutputPath = "Build/AIKO3D-development.apk";

        [MenuItem("AIKO 3D/Compilar APK Android (desarrollo)")]
        public static void BuildDevelopmentApk()
        {
            if (EditorUserBuildSettings.activeBuildTarget != BuildTarget.Android)
            {
                Debug.LogError("[AIKO] Selecciona Android en File > Build Profiles antes de compilar.");
                return;
            }

            if (!File.Exists(ScenePath))
            {
                Debug.LogError("[AIKO] No existe la escena. Ejecuta primero AIKO 3D > Crear escena de supervivencia.");
                return;
            }

            if (Shader.Find("Universal Render Pipeline/Lit") == null)
            {
                Debug.LogError("[AIKO] Falta URP/Lit. Revisa la instalación/configuración de URP.");
                return;
            }

            PlayerSettings.defaultInterfaceOrientation = UIOrientation.LandscapeLeft;
            PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android, "com.aiko.survival3d");
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel26;
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;

            Directory.CreateDirectory("Build");
            var options = new BuildPlayerOptions
            {
                scenes = new[] { ScenePath },
                locationPathName = OutputPath,
                target = BuildTarget.Android,
                options = BuildOptions.Development
            };

            Debug.Log("[AIKO] Iniciando compilación de desarrollo Android...");
            BuildReport report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result == BuildResult.Succeeded)
                Debug.Log("[AIKO] APK generado: " + Path.GetFullPath(OutputPath) +
                          " | Tamaño: " + report.summary.totalSize + " bytes. Instálalo y prueba en un Android físico.");
            else
                Debug.LogError("[AIKO] La compilación no terminó correctamente. Resultado: " +
                               report.summary.result + ". Revisa los errores anteriores en Console.");
        }
    }
}
#endif
