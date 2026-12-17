#if UNITY_EDITOR
using System.IO;
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace AikoSurvival.EditorTools
{
    public static class AikoSceneBuilder
    {
        private const string SceneFolder = "Assets/Scenes";
        private const string ScenePath = SceneFolder + "/SurvivalPrototype.unity";

        [MenuItem("AIKO 3D/Crear escena de supervivencia")]
        public static void CreateSurvivalScene()
        {
            if (!AssetDatabase.IsValidFolder(SceneFolder))
                AssetDatabase.CreateFolder("Assets", "Scenes");

            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);

            var cameraObject = new GameObject("Main Camera");
            cameraObject.tag = "MainCamera";
            cameraObject.transform.position = new Vector3(0f, 3.5f, -6f);
            cameraObject.transform.rotation = Quaternion.Euler(15f, 0f, 0f);
            cameraObject.AddComponent<Camera>();
            cameraObject.AddComponent<AudioListener>();

            var sunObject = new GameObject("Directional Light");
            sunObject.transform.rotation = Quaternion.Euler(50f, -30f, 0f);
            var sun = sunObject.AddComponent<Light>();
            sun.type = LightType.Directional;
            sun.intensity = 1.15f;
            sun.shadows = LightShadows.Soft;

            var bootstrapObject = new GameObject("AIKO 3D - Survival Bootstrap");
            bootstrapObject.AddComponent<SurvivalBootstrap>();

            RenderSettings.ambientMode = UnityEngine.Rendering.AmbientMode.Flat;
            RenderSettings.ambientLight = new Color(0.48f, 0.50f, 0.54f);
            scene.name = "SurvivalPrototype";

            EditorSceneManager.MarkSceneDirty(scene);
            if (!EditorSceneManager.SaveScene(scene, ScenePath))
            {
                Debug.LogError("[AIKO] No se pudo guardar la escena en " + ScenePath);
                return;
            }

            var scenes = new System.Collections.Generic.List<EditorBuildSettingsScene>(EditorBuildSettings.scenes);
            var found = false;
            for (var i = 0; i < scenes.Count; i++)
            {
                if (scenes[i].path != ScenePath) continue;
                scenes[i] = new EditorBuildSettingsScene(ScenePath, true);
                found = true;
                break;
            }
            if (!found) scenes.Add(new EditorBuildSettingsScene(ScenePath, true));
            EditorBuildSettings.scenes = scenes.ToArray();

            PlayerSettings.defaultInterfaceOrientation = UIOrientation.LandscapeLeft;
            PlayerSettings.companyName = "Aiko Studio";
            PlayerSettings.productName = "AIKO 3D";
            PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android, "com.aiko.survival3d");

            AssetDatabase.SaveAssets();
            AssetDatabase.Refresh();
            Debug.Log("[AIKO] Escena creada y añadida a Build Settings: " + ScenePath +
                      ". Pulsa Play para iniciar el prototipo. Esto aún no valida la compilación Android.");
        }
    }
}
#endif
