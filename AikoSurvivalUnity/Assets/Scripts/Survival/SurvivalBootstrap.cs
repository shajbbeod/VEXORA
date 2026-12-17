using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalBootstrap : MonoBehaviour {
  [SerializeField] private bool createDemoWorld=true;
  private void Start(){if(createDemoWorld)CreateWorld();}
  private void CreateWorld(){if(GameObject.Find("Ground")!=null)return;Random.InitState(1207);
   var ground=GameObject.CreatePrimitive(PrimitiveType.Plane);ground.name="Ground";ground.transform.localScale=new Vector3(12,1,12);var groundMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));groundMat.color=new Color(.24f,.39f,.22f);ground.GetComponent<Renderer>().material=groundMat;
   CreateLandmarks();
   var player=GameObject.CreatePrimitive(PrimitiveType.Capsule);player.name="Aiko - placeholder";player.transform.position=new Vector3(0,1,0);Destroy(player.GetComponent<CapsuleCollider>());player.AddComponent<CharacterController>();player.AddComponent<ThirdPersonController>();player.AddComponent<Inventory>();player.AddComponent<CraftingSystem>();player.AddComponent<PlayerInteractor>();player.AddComponent<BuildSystem>();player.AddComponent<SurvivalVitals>();player.AddComponent<WorldSave>();
   var cam=Camera.main;if(cam==null){var c=new GameObject("Main Camera");cam=c.AddComponent<Camera>();c.tag="MainCamera";c.AddComponent<AudioListener>();}var follow=cam.GetComponent<ThirdPersonCameraFollow>();if(follow==null)follow=cam.gameObject.AddComponent<ThirdPersonCameraFollow>();follow.SetTarget(player.transform);
   for(int i=0;i<14;i++){if(!TryGetResourcePosition(28f,.5f,6f,out Vector3 p))continue;var tree=GameObject.CreatePrimitive(PrimitiveType.Cylinder);tree.name="Madera recolectable";tree.transform.position=p+Vector3.up;tree.transform.localScale=new Vector3(.55f,1.8f,.55f);tree.AddComponent<ResourceNode>().Configure(ResourceType.Wood,3,"wood_"+i);var crown=GameObject.CreatePrimitive(PrimitiveType.Sphere);crown.name="Follaje";crown.transform.position=p+Vector3.up*3.4f;crown.transform.localScale=new Vector3(2.1f,2.3f,2.1f);crown.transform.SetParent(tree.transform,true);var crownMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));crownMat.color=new Color(.16f,.34f,.13f);crown.GetComponent<Renderer>().material=crownMat;Destroy(crown.GetComponent<Collider>());}
   for(int i=0;i<10;i++){if(!TryGetResourcePosition(25f,.35f,6f,out Vector3 p))continue;var rock=GameObject.CreatePrimitive(PrimitiveType.Sphere);rock.name="Piedra recolectable";rock.transform.position=p;rock.transform.localScale=Vector3.one*.8f;rock.AddComponent<ResourceNode>().Configure(ResourceType.Stone,2,"stone_"+i);}
   for(int i=0;i<12;i++){if(!TryGetResourcePosition(26f,.35f,5f,out Vector3 p))continue;var bush=GameObject.CreatePrimitive(PrimitiveType.Sphere);bush.name="Fibra recolectable";bush.transform.position=p; bush.transform.localScale=new Vector3(.9f,.55f,.9f);bush.AddComponent<ResourceNode>().Configure(ResourceType.Fiber,2,"fiber_"+i);}
   for(int i=0;i<9;i++){if(!TryGetResourcePosition(24f,.45f,5f,out Vector3 p))continue;var berry=GameObject.CreatePrimitive(PrimitiveType.Sphere);berry.name="Bayas recolectables";berry.transform.position=p;berry.transform.localScale=new Vector3(.65f,.5f,.65f);var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.72f,.12f,.32f);berry.GetComponent<Renderer>().material=mat;berry.AddComponent<ResourceNode>().Configure(ResourceType.Berries,2,"berries_"+i);}
   for(int i=0;i<7;i++){if(!TryGetResourcePosition(24f,.45f,5f,out Vector3 p))continue;var water=GameObject.CreatePrimitive(PrimitiveType.Sphere);water.name="Agua recolectable";water.transform.position=p;water.transform.localScale=new Vector3(.55f,.8f,.55f);var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.12f,.55f,.95f);water.GetComponent<Renderer>().material=mat;water.AddComponent<ResourceNode>().Configure(ResourceType.Water,1,"water_"+i);}
   var light=FindObjectOfType<Light>();if(light==null){var sun=new GameObject("Sun");light=sun.AddComponent<Light>();light.type=LightType.Directional;sun.transform.rotation=Quaternion.Euler(50,-30,0);}
   var dayNight=gameObject.AddComponent<DayNightCycle>();dayNight.SetSun(light);gameObject.AddComponent<MobileHUDBuilder>();gameObject.AddComponent<SurvivalHUD>();
  }
  private bool TryGetResourcePosition(float range,float y,float minPlayerDistance,out Vector3 position){
   Vector3 playerPosition=Vector3.zero;var player=GameObject.Find("Aiko - placeholder");if(player!=null)playerPosition=player.transform.position;
   for(int attempt=0;attempt<80;attempt++){
    Vector3 candidate=new Vector3(Random.Range(-range,range),y,Random.Range(-range,range));
    if(Vector3.Distance(candidate,playerPosition)<minPlayerDistance)continue;
    if(Vector3.Distance(candidate,new Vector3(-32f,0f,28f))<13f)continue;
    if(Vector3.Distance(candidate,new Vector3(31f,0f,25f))<10f)continue;
    position=candidate;return true;
   }
   position=Vector3.zero;return false;
  }
  private void CreateLandmarks(){
   var rockMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));rockMat.color=new Color(.32f,.34f,.33f);
   for(int i=0;i<7;i++){float a=i*Mathf.PI*2f/7f;Vector3 p=new Vector3(Mathf.Cos(a)*43f,3f,Mathf.Sin(a)*43f);var hill=GameObject.CreatePrimitive(PrimitiveType.Sphere);hill.name="Montaña decorativa";hill.transform.position=p;hill.transform.localScale=new Vector3(17f,10f,15f);hill.GetComponent<Renderer>().material=rockMat;Destroy(hill.GetComponent<Collider>());}
   var water=GameObject.CreatePrimitive(PrimitiveType.Cylinder);water.name="Laguna decorativa";water.transform.position=new Vector3(31f,.04f,25f);water.transform.localScale=new Vector3(7f,.08f,5f);var waterMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));waterMat.color=new Color(.08f,.38f,.62f,.82f);water.GetComponent<Renderer>().material=waterMat;Destroy(water.GetComponent<Collider>());
   var woodMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));woodMat.color=new Color(.30f,.16f,.08f);
   var wallMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));wallMat.color=new Color(.40f,.30f,.18f);
   var cabin=new GameObject("Cabaña de exploración");cabin.transform.position=new Vector3(-32f,0f,28f);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(0f,1.5f,3.05f),new Vector3(7f,3f,.12f),wallMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(-3.45f,1.5f,0f),new Vector3(.12f,3f,6f),wallMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(3.45f,1.5f,0f),new Vector3(.12f,3f,6f),wallMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(-2.25f,1.5f,-3.05f),new Vector3(2.4f,3f,.12f),wallMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(2.25f,1.5f,-3.05f),new Vector3(2.4f,3f,.12f),wallMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(0f,2.7f,-3.05f),new Vector3(2.1f,.6f,.12f),woodMat);
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(0f,3.25f,0f),new Vector3(4.2f,.25f,7.8f),woodMat, new Vector3(0f,0f,18f));
   AddCabinPart(cabin,PrimitiveType.Cube,new Vector3(0f,3.25f,0f),new Vector3(4.2f,.25f,7.8f),woodMat, new Vector3(0f,0f,-18f));
  }
  private void AddCabinPart(GameObject parent,PrimitiveType type,Vector3 localPosition,Vector3 scale,Material material,Vector3 rotation=default){
   var part=GameObject.CreatePrimitive(type);part.transform.SetParent(parent.transform,false);part.transform.localPosition=localPosition;part.transform.localScale=scale;part.transform.localEulerAngles=rotation;part.GetComponent<Renderer>().material=material;Destroy(part.GetComponent<Collider>());
  }
 }
}