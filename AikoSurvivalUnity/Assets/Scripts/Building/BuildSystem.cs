using System;
using System.Collections.Generic;
using UnityEngine;

namespace AikoSurvival {
 [Serializable] public class BuiltWallData { public float x,y,z,yaw; }
 [Serializable] public class BuiltWallsSave { public List<BuiltWallData> walls=new List<BuiltWallData>(); }

 public sealed class BuildSystem : MonoBehaviour {
  private const string SaveKey="AIKO3D_BUILT_WALLS_V1";
  [SerializeField] private Inventory inventory;
  [SerializeField] private Camera viewCamera;
  [SerializeField] private float placeDistance=4f;
  [SerializeField] private float rayDistance=12f;
  [SerializeField] private LayerMask groundMask=~0;
  [SerializeField] private float gridSize=1.5f;
  private bool buildMode;
  private GameObject preview;
  private readonly List<GameObject> placedWalls=new List<GameObject>();
  public bool BuildMode=>buildMode;

  private void Awake(){if(inventory==null)inventory=GetComponent<Inventory>();if(viewCamera==null)viewCamera=Camera.main;}
  private void Start(){LoadBuiltWalls();}
  public void ToggleBuildMode(){buildMode=!buildMode;if(buildMode)CreatePreview();else if(preview!=null){Destroy(preview);preview=null;}}
  private void CreatePreview(){
   if(preview!=null)return;
   preview=GameObject.CreatePrimitive(PrimitiveType.Cube);preview.name="Vista previa de pared";
   preview.transform.localScale=new Vector3(3,2,.2f);
   var col=preview.GetComponent<Collider>();if(col!=null)Destroy(col);
   var renderer=preview.GetComponent<Renderer>();
   if(renderer!=null){var shader=Shader.Find("Universal Render Pipeline/Lit")??Shader.Find("Standard");if(shader!=null){var mat=new Material(shader);mat.color=new Color(.2f,.8f,.3f,.45f);renderer.material=mat;}}
  }
  private bool GetPlacement(out Vector3 position,out Quaternion rotation){
   position=transform.position+transform.forward*placeDistance;
   rotation=Quaternion.Euler(0,transform.eulerAngles.y,0);
   if(viewCamera!=null&&Physics.Raycast(viewCamera.transform.position,viewCamera.transform.forward,out var hit,rayDistance,groundMask)){
    if(hit.collider.GetComponentInParent<ResourceNode>()!=null)return false;
    position=hit.point;
    position.x=Mathf.Round(position.x/gridSize)*gridSize;
    position.z=Mathf.Round(position.z/gridSize)*gridSize;
    rotation=Quaternion.Euler(0,transform.eulerAngles.y,0);
    return true;
   }
   return false;
  }
  private void Update(){if(!buildMode||preview==null)return;if(GetPlacement(out var p,out var r)){preview.SetActive(true);preview.transform.SetPositionAndRotation(p+Vector3.up,r);}else preview.SetActive(false);}
  public bool PlaceWoodWall(){
   if(!buildMode||inventory==null||!GetPlacement(out var p,out var r)||!inventory.Spend(ResourceType.Wood,2))return false;
   CreateWall(p+Vector3.up,r);SaveBuiltWalls();return true;
  }
  private void CreateWall(Vector3 position,Quaternion rotation){
   var wall=GameObject.CreatePrimitive(PrimitiveType.Cube);wall.name="Refugio - pared";
   wall.transform.SetPositionAndRotation(position,rotation);wall.transform.localScale=new Vector3(3,2,.2f);
   placedWalls.Add(wall);
  }
  public void SaveBuiltWalls(){
   var data=new BuiltWallsSave();
   foreach(var wall in placedWalls){if(wall==null)continue;var p=wall.transform.position;data.walls.Add(new BuiltWallData{x=p.x,y=p.y,z=p.z,yaw=wall.transform.eulerAngles.y});}
   PlayerPrefs.SetString(SaveKey,JsonUtility.ToJson(data));PlayerPrefs.Save();
  }
  private void LoadBuiltWalls(){
   if(!PlayerPrefs.HasKey(SaveKey))return;
   var json=PlayerPrefs.GetString(SaveKey);if(string.IsNullOrEmpty(json))return;
   var data=JsonUtility.FromJson<BuiltWallsSave>(json);if(data==null||data.walls==null)return;
   foreach(var item in data.walls){if(item==null)continue;CreateWall(new Vector3(item.x,item.y,item.z),Quaternion.Euler(0,item.yaw,0));}
  }
  private void OnApplicationPause(bool pause){if(pause)SaveBuiltWalls();}
  private void OnApplicationQuit(){SaveBuiltWalls();}
 }
}