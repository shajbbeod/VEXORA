using UnityEngine;
namespace AikoSurvival {
 public sealed class BuildSystem : MonoBehaviour {
  [SerializeField] private Inventory inventory;
  [SerializeField] private Camera viewCamera;
  [SerializeField] private float placeDistance=4f;
  [SerializeField] private LayerMask groundMask=~0;
  private bool buildMode;
  private GameObject preview;
  public bool BuildMode=>buildMode;
  private void Awake(){if(inventory==null)inventory=GetComponent<Inventory>();if(viewCamera==null)viewCamera=Camera.main;}
  public void ToggleBuildMode(){buildMode=!buildMode;if(buildMode)CreatePreview();else if(preview!=null){Destroy(preview);preview=null;}}
  private void CreatePreview(){if(preview!=null)return;preview=GameObject.CreatePrimitive(PrimitiveType.Cube);preview.name="Vista previa de pared";preview.transform.localScale=new Vector3(3,2,.2f);var col=preview.GetComponent<Collider>();if(col!=null)Destroy(col);var renderer=preview.GetComponent<Renderer>();if(renderer!=null){var mat=new Material(Shader.Find("Universal Render Pipeline/Lit") ?? Shader.Find("Standard"));mat.color=new Color(.2f,.8f,.3f,.45f);renderer.material=mat;}}
  private bool GetPlacement(out Vector3 position,out Quaternion rotation){position=transform.position+transform.forward*placeDistance;rotation=Quaternion.Euler(0,transform.eulerAngles.y,0);if(viewCamera!=null&&Physics.Raycast(viewCamera.transform.position,viewCamera.transform.forward,out var hit,12f,groundMask)){position=hit.point;rotation=Quaternion.Euler(0,transform.eulerAngles.y,0);return true;}return false;}
  private void Update(){if(!buildMode||preview==null)return;if(GetPlacement(out var p,out var r)){preview.transform.SetPositionAndRotation(p+Vector3.up, r);}}
  public bool PlaceWoodWall(){if(!buildMode||inventory==null||!GetPlacement(out var p,out var r)||!inventory.Spend(ResourceType.Wood,2))return false;var wall=GameObject.CreatePrimitive(PrimitiveType.Cube);wall.name="Refugio - pared";wall.transform.SetPositionAndRotation(p+Vector3.up,r);wall.transform.localScale=new Vector3(3,2,.2f);return true;}
 }
}