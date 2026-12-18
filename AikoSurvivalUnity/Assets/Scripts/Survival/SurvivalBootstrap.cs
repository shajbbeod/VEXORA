using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalBootstrap : MonoBehaviour {
  [SerializeField] private bool createDemoWorld=true;
  private void Start(){if(createDemoWorld)CreateWorld();}
  private void CreateWorld(){if(GameObject.Find("Ground")!=null)return;Random.InitState(1207);
   var ground=GameObject.CreatePrimitive(PrimitiveType.Plane);ground.name="Ground";ground.transform.localScale=new Vector3(12,1,12);var groundMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));groundMat.color=new Color(.24f,.39f,.22f);ground.GetComponent<Renderer>().material=groundMat;
   CreateLandmarks();
   CreateCaveAndMinerals();
   CreateExplorationCaches();
   var player=GameObject.CreatePrimitive(PrimitiveType.Capsule);player.name="Aiko - placeholder";player.transform.position=new Vector3(0,1,0);Destroy(player.GetComponent<CapsuleCollider>());player.AddComponent<CharacterController>();player.AddComponent<ThirdPersonController>();player.AddComponent<Inventory>();player.AddComponent<CraftingSystem>();player.AddComponent<SurvivalVitals>();player.AddComponent<WorldSave>();player.AddComponent<SurvivalQuestTracker>();player.AddComponent<SurvivalProgression>();player.AddComponent<PlayerInteractor>();player.AddComponent<PlayerCombat>();player.AddComponent<BuildSystem>();
   var cam=Camera.main;if(cam==null){var c=new GameObject("Main Camera");cam=c.AddComponent<Camera>();c.tag="MainCamera";c.AddComponent<AudioListener>();}var follow=cam.GetComponent<ThirdPersonCameraFollow>();if(follow==null)follow=cam.gameObject.AddComponent<ThirdPersonCameraFollow>();follow.SetTarget(player.transform);
   for(int i=0;i<14;i++){if(!TryGetResourcePosition(28f,.5f,6f,out Vector3 p))continue;var tree=GameObject.CreatePrimitive(PrimitiveType.Cylinder);tree.name="Madera recolectable";tree.transform.position=p+Vector3.up;tree.transform.localScale=new Vector3(.55f,1.8f,.55f);tree.AddComponent<ResourceNode>().Configure(ResourceType.Wood,3,"wood_"+i);var crown=GameObject.CreatePrimitive(PrimitiveType.Sphere);crown.name="Follaje";crown.transform.position=p+Vector3.up*3.4f;crown.transform.localScale=new Vector3(2.1f,2.3f,2.1f);crown.transform.SetParent(tree.transform,true);var crownMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));crownMat.color=new Color(.16f,.34f,.13f);crown.GetComponent<Renderer>().material=crownMat;Destroy(crown.GetComponent<Collider>());}
   for(int i=0;i<10;i++){if(!TryGetResourcePosition(25f,.35f,6f,out Vector3 p))continue;var rock=GameObject.CreatePrimitive(PrimitiveType.Sphere);rock.name="Piedra recolectable";rock.transform.position=p;rock.transform.localScale=Vector3.one*.8f;rock.AddComponent<ResourceNode>().Configure(ResourceType.Stone,2,"stone_"+i);}
   for(int i=0;i<12;i++){if(!TryGetResourcePosition(26f,.35f,5f,out Vector3 p))continue;var bush=GameObject.CreatePrimitive(PrimitiveType.Sphere);bush.name="Fibra recolectable";bush.transform.position=p; bush.transform.localScale=new Vector3(.9f,.55f,.9f);bush.AddComponent<ResourceNode>().Configure(ResourceType.Fiber,2,"fiber_"+i);}
   for(int i=0;i<9;i++){if(!TryGetResourcePosition(24f,.45f,5f,out Vector3 p))continue;var berry=GameObject.CreatePrimitive(PrimitiveType.Sphere);berry.name="Bayas recolectables";berry.transform.position=p;berry.transform.localScale=new Vector3(.65f,.5f,.65f);var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.72f,.12f,.32f);berry.GetComponent<Renderer>().material=mat;berry.AddComponent<ResourceNode>().Configure(ResourceType.Berries,2,"berries_"+i);}
   for(int i=0;i<7;i++){if(!TryGetResourcePosition(24f,.45f,5f,out Vector3 p))continue;var water=GameObject.CreatePrimitive(PrimitiveType.Sphere);water.name="Agua recolectable";water.transform.position=p;water.transform.localScale=new Vector3(.55f,.8f,.55f);var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.12f,.55f,.95f);water.GetComponent<Renderer>().material=mat;water.AddComponent<ResourceNode>().Configure(ResourceType.Water,1,"water_"+i);}
   var light=FindObjectOfType<Light>();if(light==null){var sun=new GameObject("Sun");light=sun.AddComponent<Light>();light.type=LightType.Directional;sun.transform.rotation=Quaternion.Euler(50,-30,0);}
   var dayNight=gameObject.AddComponent<DayNightCycle>();dayNight.SetSun(light);var worldEvents=gameObject.AddComponent<WorldEventDirector>();worldEvents.Configure(dayNight);var sanctum=gameObject.AddComponent<ShadowSanctumBuilder>();sanctum.Configure(player.transform);CreateInitialEnemies(player.transform);var waves=gameObject.AddComponent<NightEnemySpawner>();waves.Configure(player.transform,dayNight);gameObject.AddComponent<MobileHUDBuilder>();gameObject.AddComponent<SurvivalHUD>();
  }

  private void CreateInitialEnemies(Transform player){
   CreateEnemy("Depredador del bosque",new Vector3(13f,1f,12f),player,new Color(.48f,.12f,.16f),false,3.2f,8f,20f,80f);
   CreateEnemy("Depredador del bosque",new Vector3(-18f,1f,-10f),player,new Color(.48f,.12f,.16f),false,3.2f,8f,20f,80f);
   CreateEnemy("Guerrero corrompido",new Vector3(-25f,1f,-18f),player,new Color(.18f,.24f,.34f),false,2.3f,12f,22f,150f);
   CreateEnemy("Guerrero corrompido",new Vector3(27f,1f,8f),player,new Color(.18f,.24f,.34f),false,2.3f,12f,22f,150f);
   CreateEnemy("Coloso mutante - jefe",new Vector3(20f,1f,-21f),player,new Color(.30f,.12f,.38f),true,1.8f,18f,30f,520f);
  }
  private void CreateEnemy(string title,Vector3 position,Transform player,Color color,bool boss,float speed,float damage,float range,float health){
   var enemy=GameObject.CreatePrimitive(PrimitiveType.Capsule);enemy.name=title;enemy.transform.position=position;
   enemy.transform.localScale=boss?new Vector3(2.7f,3.2f,2.7f):new Vector3(1f,1.25f,1f);
   var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=color;enemy.GetComponent<Renderer>().material=mat;
   enemy.AddComponent<EnemyAI>().Configure(player,boss,speed,damage,range,health);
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
  private void CreateCaveAndMinerals(){
   Vector3 center=new Vector3(20f,0f,-29f);
   var stoneMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));stoneMat.color=new Color(.20f,.22f,.24f);
   var innerMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));innerMat.color=new Color(.055f,.065f,.085f);
   for(int i=0;i<9;i++){
    float x=(i-4)*2.15f;float height= i==0||i==8?3.2f:4.6f;
    var boulder=GameObject.CreatePrimitive(PrimitiveType.Sphere);boulder.name="Roca de cueva";boulder.transform.position=center+new Vector3(x,height*.55f,0f);boulder.transform.localScale=new Vector3(2.8f,height,4.2f);boulder.GetComponent<Renderer>().material=stoneMat;Destroy(boulder.GetComponent<Collider>());
   }
   var darkness=GameObject.CreatePrimitive(PrimitiveType.Cube);darkness.name="Interior oscuro de cueva";darkness.transform.position=center+new Vector3(0f,1.5f,1.8f);darkness.transform.localScale=new Vector3(8f,3f,.2f);darkness.GetComponent<Renderer>().material=innerMat;Destroy(darkness.GetComponent<Collider>());
   var ironMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));ironMat.color=new Color(.42f,.30f,.22f);
   var crystalMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));crystalMat.color=new Color(.18f,.78f,.95f);
   for(int i=0;i<5;i++){
    Vector3 p=center+new Vector3(Random.Range(-5.5f,5.5f),.55f,Random.Range(-2.5f,2.5f));
    var ore=GameObject.CreatePrimitive(PrimitiveType.Sphere);ore.name="Mineral de hierro";ore.transform.position=p;ore.transform.localScale=new Vector3(1.05f,.85f,.9f);ore.GetComponent<Renderer>().material=ironMat;ore.AddComponent<ResourceNode>().Configure(ResourceType.Iron,2,"iron_cave_"+i);
   }
   for(int i=0;i<4;i++){
    Vector3 p=center+new Vector3(Random.Range(-5f,5f),.7f,Random.Range(-2.2f,2.2f));
    var gem=GameObject.CreatePrimitive(PrimitiveType.Cube);gem.name="Cristal azul";gem.transform.position=p;gem.transform.localScale=new Vector3(.55f,1.35f,.55f);gem.transform.rotation=Quaternion.Euler(0f,0f,Random.Range(-18f,18f));gem.GetComponent<Renderer>().material=crystalMat;gem.AddComponent<ResourceNode>().Configure(ResourceType.Crystal,1,"crystal_cave_"+i);
   }
  }
  private void CreateExplorationCaches(){
   Vector3[] locations={
    new Vector3(-22f,0f,-22f),
    new Vector3(32f,0f,-12f),
    new Vector3(-5f,0f,39f)
   };
   var woodMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));woodMat.color=new Color(.28f,.13f,.055f);
   var metalMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));metalMat.color=new Color(.72f,.53f,.18f);
   var crystalMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));crystalMat.color=new Color(.12f,.72f,.95f);
   for(int i=0;i<locations.Length;i++){
    var chest=new GameObject("Alijo antiguo "+(i+1));chest.transform.position=locations[i];
    var basePart=GameObject.CreatePrimitive(PrimitiveType.Cube);basePart.name="Cofre con cristales";basePart.transform.SetParent(chest.transform,false);basePart.transform.localPosition=new Vector3(0f,.55f,0f);basePart.transform.localScale=new Vector3(1.35f,1.05f,.9f);basePart.GetComponent<Renderer>().material=woodMat;
    basePart.AddComponent<ResourceNode>().Configure(ResourceType.Crystal,2,"exploration_cache_"+i);
    var lid=GameObject.CreatePrimitive(PrimitiveType.Cube);lid.name="Tapa del alijo";lid.transform.SetParent(chest.transform,false);lid.transform.localPosition=new Vector3(0f,1.18f,0f);lid.transform.localScale=new Vector3(1.42f,.22f,.98f);lid.GetComponent<Renderer>().material=woodMat;Destroy(lid.GetComponent<Collider>());
    var band=GameObject.CreatePrimitive(PrimitiveType.Cube);band.name="Banda metálica";band.transform.SetParent(chest.transform,false);band.transform.localPosition=new Vector3(0f,.62f,-.47f);band.transform.localScale=new Vector3(.16f,.95f,.035f);band.GetComponent<Renderer>().material=metalMat;Destroy(band.GetComponent<Collider>());
    var gem=GameObject.CreatePrimitive(PrimitiveType.Sphere);gem.name="Marca de cristal";gem.transform.SetParent(chest.transform,false);gem.transform.localPosition=new Vector3(0f,1.42f,0f);gem.transform.localScale=Vector3.one*.28f;gem.GetComponent<Renderer>().material=crystalMat;Destroy(gem.GetComponent<Collider>());
   }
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