#if UNITY_EDITOR
using UnityEditor;
using UnityEditor.Build;
using UnityEngine;

namespace AikoSurvival.EditorTools
{
    public static class AikoCloudBuild
    {
        // Entry point for the GitHub Actions Unity builder.
        public static void BuildAndroid()
        {
            Debug.Log("[AIKO] Preparando proyecto para compilación Android en la nube...");
            if (!EditorUserBuildSettings.SwitchActiveBuildTarget(BuildTargetGroup.Android, BuildTarget.Android))
                throw new BuildFailedException("[AIKO] No se pudo cambiar la plataforma activa a Android.");

            AikoSceneBuilder.CreateSurvivalScene();
            AikoAndroidBuild.BuildDevelopmentApk();
        }
    }
}
#endif
