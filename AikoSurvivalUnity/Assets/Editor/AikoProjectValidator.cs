#if UNITY_EDITOR
using System;
using System.Collections.Generic;
using UnityEditor;
using UnityEngine;
using UnityEditor.Build;

namespace AikoSurvival.EditorTools
{
    public static class AikoProjectValidator
    {
        [MenuItem("AIKO 3D/Diagnostico del proyecto")]
        public static void RunDiagnostics()
        {
            var errors = new List<string>();
            var warnings = new List<string>();
            CheckFile("Assets/Scripts/Player/ThirdPersonController.cs", errors);
            CheckFile("Assets/Scripts/Player/TouchJoystick.cs", errors);
            CheckFile("Assets/Scripts/Combat/PlayerCombat.cs", errors);
            CheckFile("Assets/Scripts/Combat/EnemyAI.cs", errors);
            CheckFile("Assets/Scripts/Survival/Inventory.cs", errors);
            CheckFile("Assets/Scripts/Survival/CraftingSystem.cs", errors);
            CheckFile("Assets/Scripts/Survival/WorldSave.cs", errors);
            CheckFile("Assets/Scripts/Survival/SurvivalBootstrap.cs", errors);
            CheckFile("Assets/Scripts/Building/BuildSystem.cs", errors);
            CheckFile("Assets/Scripts/UI/MobileHUDBuilder.cs", errors);

            if (EditorUserBuildSettings.activeBuildTarget != BuildTarget.Android)
                warnings.Add("La plataforma activa no es Android. Cambia a Android en Build Settings.");
            if (PlayerSettings.defaultInterfaceOrientation != UIOrientation.LandscapeLeft &&
                PlayerSettings.defaultInterfaceOrientation != UIOrientation.LandscapeRight &&
                PlayerSettings.defaultInterfaceOrientation != UIOrientation.AutoRotation)
                warnings.Add("La orientación predeterminada no está configurada en horizontal.");
            bool prototypeSceneEnabled = false;
            foreach (var scene in EditorBuildSettings.scenes)
                if (scene.enabled && scene.path == "Assets/Scenes/SurvivalPrototype.unity") prototypeSceneEnabled = true;
            if (!prototypeSceneEnabled)
                warnings.Add("La escena SurvivalPrototype no está creada o habilitada en Build Settings. Usa AIKO 3D > Crear escena de supervivencia.");
            if (Shader.Find("Universal Render Pipeline/Lit") == null)
                warnings.Add("No se encontró URP/Lit; revisa que URP esté instalado y configurado.");

            Debug.Log("=== AIKO 3D: DIAGNÓSTICO ===");
            foreach (var warning in warnings) Debug.LogWarning("[AIKO] " + warning);
            foreach (var error in errors) Debug.LogError("[AIKO] " + error);
            if (errors.Count == 0 && warnings.Count == 0)
                Debug.Log("[AIKO] Comprobaciones estáticas superadas. Esto no sustituye Play Mode ni una compilación Android.");
            else
                Debug.Log("[AIKO] Diagnóstico terminado: " + errors.Count + " errores de archivos y " + warnings.Count + " advertencias.");
        }

        private static void CheckFile(string path, List<string> errors)
        {
            if (AssetDatabase.LoadAssetAtPath<MonoScript>(path) == null)
                errors.Add("Falta el script: " + path);
        }
    }
}
#endif
