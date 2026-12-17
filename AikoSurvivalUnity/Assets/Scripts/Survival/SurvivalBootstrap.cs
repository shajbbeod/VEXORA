using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalBootstrap : MonoBehaviour {
  [SerializeField] private bool createDemoWorld=true;
  private void Start(){if(createDemoWorld)CreateWorld();}
  private void CreateWorld(){if(GameObject.Find("Ground")!=null)return;Random.InitState(1207);
   var ground=GameObject.CreatePrimitive(PrimitiveType.Plane);ground.name="Ground";ground.transform.localScale=new Vector3(12,1,12);
   var player=GameObject.CreatePrimitive(PrimitiveType.Capsule);player.name="Aiko - placeholder";player.transform.position=new Vector3(0,1,0);Destroy(player.GetComponent<CapsuleCollider>());player.AddComponent<CharacterController>();player.AddComponent<ThirdPersonController>();player.AddComponent<Inventory>();player.AddComponent<CraftingSystem>();player.AddComponent<PlayerInteractor>();player.AddComponent<BuildSystem>();player.AddComponent<SurvivalVitals>();player.AddComponent<WorldSave>();
   var cam=Camera.main;if(cam==null){var c=new GameObject("Main Camera");cam=c.AddComponent<Camera>();c.tag="MainCamera";c.AddComponent<AudioListener>();}var follow=cam.GetComponent<ThirdPersonCameraFollow>();if(follow==null)follow=cam.gameObject.AddComponent<ThirdPersonCameraFollow>();follow.SetTarget(player.transform);
   for(int i=0;i<14;i++){Vector3 p=new Vector3(Random.Range(-28,28),.5f,Random.Range(-28,28));if(Vector3.Distance(p,player.transform.position)<6)continue;var tree=GameObject.CreatePrimitive(PrimitiveType.Cylinder);tree.name="Madera recolectable";tree.transform.position=p+Vector3.up;tree.transform.localScale=new Vector3(.55f,1.8f,.55f);tree.AddComponent<ResourceNode>().Configure(ResourceType.Wood,3,"wood_"+i);}
   for(int i=0;i<10;i++){Vector3 p=new Vector3(Random.Range(-25,25),.35f,Random.Range(-25,25));var rock=GameObject.CreatePrimitive(PrimitiveType.Sphere);rock.name="Piedra recolectable";rock.transform.position=p;rock.transform.localScale=Vector3.one*.8f;rock.AddComponent<ResourceNode>().Configure(ResourceType.Stone,2,"stone_"+i);}
   for(int i=0;i<12;i++){Vector3 p=new Vector3(Random.Range(-26,26),.35f,Random.Range(-26,26));if(Vector3.Distance(p,player.transform.position)<5)continue;var bush=GameObject.CreatePrimitive(PrimitiveType.Sphere);bush.name="Fibra recolectable";bush.transform.position=p; bush.transform.localScale=new Vector3(.9f,.55f,.9f);bush.AddComponent<ResourceNode>().Configure(ResourceType.Fiber,2,"fiber_"+i);}
   var light=FindObjectOfType<Light>();if(light==null){var sun=new GameObject("Sun");light=sun.AddComponent<Light>();light.type=LightType.Directional;sun.transform.rotation=Quaternion.Euler(50,-30,0);}
   gameObject.AddComponent<MobileHUDBuilder>();gameObject.AddComponent<SurvivalHUD>();
  }
 }
}