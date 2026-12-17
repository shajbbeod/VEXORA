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
        private static string OutputPath => Path.GetFullPath(Path.Combine(Application.dataPath, "..", "Build", "AIKO3D-development.apk"));

        [MenuItem("AIKO 3D/Compilar APK Android (desarrollo)")]
        public static void BuildDevelopmentApk()
        {
            if (EditorUserBuildSettings.activeBuildTarget != BuildTarget.Android)
            {
                throw new BuildFailedException("[AIKO] Selecciona Android en File > Build Profiles antes de compilar.");
            }

            if (!File.Exists(ScenePath))
            {
                throw new BuildFailedException("[AIKO] No existe la escena. Ejecuta primero AIKO 3D > Crear escena de supervivencia.");
            }

            if (Shader.Find("Universal Render Pipeline/Lit") == null)
            {
                throw new BuildFailedException("[AIKO] Falta URP/Lit. Revisa la instalación/configuración de URP.");
            }

            PlayerSettings.defaultInterfaceOrientation = UIOrientation.LandscapeLeft;
            PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android, "com.aiko.survival3d");
            PlayerSettings.Android.minSdkVersion = AndroidSdkVersions.AndroidApiLevel26;
            PlayerSettings.Android.targetArchitectures = AndroidArchitecture.ARM64;

            Directory.CreateDirectory(Path.GetDirectoryName(OutputPath));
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
                throw new BuildFailedException("[AIKO] La compilación no terminó correctamente. Resultado: " +
                               report.summary.result + ". Revisa los errores anteriores en Console.");
        }
    }
}
#endif
