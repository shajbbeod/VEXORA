using System;
using System.Collections.Generic;
using UnityEngine;

namespace AikoSurvival {
 public enum BuildPieceType { Foundation, Wall, DoorFrame, Roof, Window }
 [Serializable] public class BuiltPieceData { public float x,y,z,yaw; public BuildPieceType type; }
 [Serializable] public class BuiltPiecesSave { public List<BuiltPieceData> pieces=new List<BuiltPieceData>(); }

 public sealed class BuildSystem : MonoBehaviour {
  private const string SaveKey="AIKO3D_BUILT_PIECES_V2";
  private const string LegacySaveKey="AIKO3D_BUILT_WALLS_V1";
  [SerializeField] private Inventory inventory;
  [SerializeField] private Camera viewCamera;
  [SerializeField] private float rayDistance=12f;
  [SerializeField] private LayerMask groundMask=~0;
  [SerializeField] private float gridSize=1.5f;
  [SerializeField] private float overlapPadding=.04f;
  private bool buildMode;
  private float yaw;
  private BuildPieceType selected=BuildPieceType.Wall;
  private GameObject preview;
  private readonly List<GameObject> placedPieces=new List<GameObject>();
  private WorldSave worldSave;
  public bool BuildMode=>buildMode;
  public BuildPieceType SelectedPiece=>selected;

  private void Awake(){if(inventory==null)inventory=GetComponent<Inventory>();worldSave=GetComponent<WorldSave>();if(viewCamera==null&&Camera.main!=null)viewCamera=Camera.main;}
  private void Start(){LoadBuiltPieces();}
  public void ToggleBuildMode(){buildMode=!buildMode;if(buildMode)CreatePreview();else if(preview!=null){Destroy(preview);preview=null;}}
  public void SelectNextPiece(){selected=(BuildPieceType)(((int)selected+1)%5);UpdatePreviewShape();}
  public void SelectPiece(BuildPieceType type){selected=type;UpdatePreviewShape();}
  public void RotatePiece(){yaw=(yaw+90f)%360f;}
  private Vector3 PieceSize(){return SizeFor(selected);}
  private int PieceCost(){switch(selected){case BuildPieceType.Foundation:return 3;case BuildPieceType.DoorFrame:return 3;case BuildPieceType.Roof:return 4;case BuildPieceType.Window:return 3;default:return 2;}}
  private void CreatePreview(){
   if(preview!=null)return;
   preview=GameObject.CreatePrimitive(PrimitiveType.Cube);preview.name="Vista previa de construcción";
   var col=preview.GetComponent<Collider>();if(col!=null)Destroy(col);
   var renderer=preview.GetComponent<Renderer>();if(renderer!=null){var shader=Shader.Find("Universal Render Pipeline/Lit")??Shader.Find("Standard");if(shader!=null){var mat=new Material(shader);mat.color=new Color(.2f,.85f,.35f,.5f);renderer.material=mat;}}
   UpdatePreviewShape();
  }
  private void UpdatePreviewShape(){if(preview!=null)preview.transform.localScale=PieceSize();}
  private bool GetPlacement(out Vector3 position,out Quaternion rotation){
   position=transform.position+transform.forward*3f;rotation=Quaternion.Euler(0,yaw,0);
   if(viewCamera==null)return false;
   var hits=Physics.RaycastAll(viewCamera.transform.position,viewCamera.transform.forward,rayDistance,groundMask);
   Array.Sort(hits,(a,b)=>a.distance.CompareTo(b.distance));
   bool foundGround=false;RaycastHit groundHit=default;
   foreach(var hit in hits){
    if(hit.collider==null||hit.collider.transform.IsChildOf(transform))continue;
    if(hit.collider.GetComponentInParent<ResourceNode>()!=null)continue;
    if(hit.collider.GetComponentInParent<BuildPieceMarker>()!=null)continue;
    if(hit.collider.gameObject.name!="Ground")continue;
    groundHit=hit;foundGround=true;break;
   }
   if(!foundGround)return false;
   position=groundHit.point;
   position.x=Mathf.Round(position.x/gridSize)*gridSize;
   position.z=Mathf.Round(position.z/gridSize)*gridSize;
   if(selected==BuildPieceType.Foundation)position.y+=.12f;
   else if(selected==BuildPieceType.Roof)position.y+=2.15f;
   else position.y+=1f;
   rotation=Quaternion.Euler(0,yaw,0);return true;
  }
  private bool HasBuildOverlap(Vector3 position,Quaternion rotation){
   Vector3 half=SizeFor(selected)*.5f-Vector3.one*overlapPadding;
   half=Vector3.Max(half,Vector3.one*.05f);
   var hits=Physics.OverlapBox(position,half,rotation,~0,QueryTriggerInteraction.Ignore);
   foreach(var hit in hits){
    if(hit==null||hit.transform.IsChildOf(transform))continue;
    var marker=hit.GetComponentInParent<BuildPieceMarker>();
    if(marker!=null)return true;
   }
   return false;
  }
  private void Update(){
   if(!buildMode)return;
   if(Input.GetKeyDown(KeyCode.Q))SelectNextPiece();
   if(Input.GetKeyDown(KeyCode.E))RotatePiece();
   if(preview==null)CreatePreview();
   if(GetPlacement(out var p,out var r)){preview.SetActive(true);preview.transform.SetPositionAndRotation(p,r);}else preview.SetActive(false);
  }
  public bool PlaceWoodWall(){
   if(!buildMode||inventory==null||!GetPlacement(out var p,out var r)||HasBuildOverlap(p,r))return false;
   int cost=PieceCost();if(!inventory.Spend(ResourceType.Wood,cost))return false;
   CreatePiece(selected,p,r);SaveBuiltPieces();if(worldSave!=null)worldSave.Save();return true;
  }
  private void CreatePiece(BuildPieceType type,Vector3 position,Quaternion rotation){
   var root=new GameObject("Refugio - "+PieceNameFor(type));
   root.transform.SetPositionAndRotation(position,rotation);
   if(type==BuildPieceType.DoorFrame){
    CreateSegment(root.transform,"Pilar izquierdo",new Vector3(-1.2f,0,0),new Vector3(.6f,2.5f,.2f));
    CreateSegment(root.transform,"Pilar derecho",new Vector3(1.2f,0,0),new Vector3(.6f,2.5f,.2f));
    CreateSegment(root.transform,"Dintel",new Vector3(0,1.15f,0),new Vector3(1.8f,.2f,.2f));
   } else if(type==BuildPieceType.Window){
    CreateSegment(root.transform,"Lateral izquierdo",new Vector3(-1.2f,0,0),new Vector3(.6f,2f,.2f));
    CreateSegment(root.transform,"Lateral derecho",new Vector3(1.2f,0,0),new Vector3(.6f,2f,.2f));
    CreateSegment(root.transform,"Dintel ventana",new Vector3(0,.85f,0),new Vector3(1.8f,.3f,.2f));
    CreateSegment(root.transform,"Antepecho ventana",new Vector3(0,-.85f,0),new Vector3(1.8f,.3f,.2f));
   } else {
    var part=GameObject.CreatePrimitive(PrimitiveType.Cube);part.name="Pieza";part.transform.SetParent(root.transform,false);part.transform.localPosition=Vector3.zero;part.transform.localRotation=Quaternion.identity;part.transform.localScale=SizeFor(type);
    part.AddComponent<BuildPieceMarker>();
   }
   if(type==BuildPieceType.DoorFrame)foreach(Transform child in root.transform)if(child.GetComponent<BuildPieceMarker>()==null)child.gameObject.AddComponent<BuildPieceMarker>();
   placedPieces.Add(root);
  }
  private void CreateSegment(Transform parent,string name,Vector3 localPosition,Vector3 size){
   var part=GameObject.CreatePrimitive(PrimitiveType.Cube);part.name=name;part.transform.SetParent(parent,false);part.transform.localPosition=localPosition;part.transform.localScale=size;part.AddComponent<BuildPieceMarker>();
  }
  private Vector3 SizeFor(BuildPieceType type){switch(type){case BuildPieceType.Foundation:return new Vector3(3,.25f,3);case BuildPieceType.DoorFrame:return new Vector3(3,2.5f,.2f);case BuildPieceType.Roof:return new Vector3(3,.2f,3);default:return new Vector3(3,2,.2f);}}
  private string PieceNameFor(BuildPieceType type){switch(type){case BuildPieceType.Foundation:return "cimiento";case BuildPieceType.DoorFrame:return "marco de puerta";case BuildPieceType.Roof:return "techo";case BuildPieceType.Window:return "ventana";default:return "pared";}}
  public bool DemolishTarget(){
   if(viewCamera==null)return false;
   if(!Physics.Raycast(viewCamera.transform.position,viewCamera.transform.forward,out var hit,rayDistance,~0))return false;
   var marker=hit.collider.GetComponentInParent<BuildPieceMarker>();
   if(marker==null)return false;
   Transform root=marker.transform;
   while(root.parent!=null&&root.parent.GetComponent<BuildPieceMarker>()==null)root=root.parent;
   GameObject target=root.gameObject;
   if(!target.name.StartsWith("Refugio - "))return false;
   placedPieces.Remove(target);Destroy(target);SaveBuiltPieces();return true;
  }
  public void SaveBuiltPieces(){
   var data=new BuiltPiecesSave();foreach(var piece in placedPieces){if(piece==null)continue;var p=piece.transform.position;data.pieces.Add(new BuiltPieceData{x=p.x,y=p.y,z=p.z,yaw=piece.transform.eulerAngles.y,type=ParseType(piece.name)});}
   PlayerPrefs.SetString(SaveKey,JsonUtility.ToJson(data));PlayerPrefs.Save();
  }
  private BuildPieceType ParseType(string name){if(name.Contains("cimiento"))return BuildPieceType.Foundation;if(name.Contains("marco"))return BuildPieceType.DoorFrame;if(name.Contains("techo"))return BuildPieceType.Roof;if(name.Contains("ventana"))return BuildPieceType.Window;return BuildPieceType.Wall;}
  private void LoadBuiltPieces(){
   if(PlayerPrefs.HasKey(SaveKey)){var data=JsonUtility.FromJson<BuiltPiecesSave>(PlayerPrefs.GetString(SaveKey));if(data?.pieces!=null)foreach(var item in data.pieces)if(item!=null)CreatePiece(item.type,new Vector3(item.x,item.y,item.z),Quaternion.Euler(0,item.yaw,0));return;}
   if(PlayerPrefs.HasKey(LegacySaveKey)){var legacy=JsonUtility.FromJson<LegacyWallsSave>(PlayerPrefs.GetString(LegacySaveKey));if(legacy?.walls!=null)foreach(var item in legacy.walls)if(item!=null)CreatePiece(BuildPieceType.Wall,new Vector3(item.x,item.y,item.z),Quaternion.Euler(0,item.yaw,0));SaveBuiltPieces();}
  }
  [Serializable] private class LegacyWallData{public float x,y,z,yaw;}
  [Serializable] private class LegacyWallsSave{public List<LegacyWallData> walls=new List<LegacyWallData>();}
  private void OnApplicationPause(bool pause){if(pause)SaveBuiltPieces();}
  private void OnApplicationQuit(){SaveBuiltPieces();}
 }
 public sealed class BuildPieceMarker : MonoBehaviour { }
}