using UnityEngine;

namespace AikoSurvival {
 public sealed class ShadowSanctumBuilder : MonoBehaviour {
  private static readonly Vector3 DungeonCenter=new Vector3(0f,-35f,0f);
  public void Configure(Transform player){
   if(player==null||GameObject.Find("Santuario de las Sombras - suelo")!=null)return;
   BuildRoom();
   CreatePortal("Portal al Santuario",new Vector3(36f,1.2f,30f),new Vector3(0f,-33.35f,11.2f),"ENTRAR AL SANTUARIO");
   CreatePortal("Portal de regreso",new Vector3(0f,-33.35f,11.2f),new Vector3(36f,1.2f,32.8f),"SALIR DEL SANTUARIO");
   CreateGuardian(player);
   CreateTreasure();
  }
  private void BuildRoom(){
   var stone=MakeMaterial(new Color(.16f,.18f,.23f));
   var trim=MakeMaterial(new Color(.32f,.27f,.39f));
   var floor=GameObject.CreatePrimitive(PrimitiveType.Cube);floor.name="Santuario de las Sombras - suelo";floor.transform.position=DungeonCenter+Vector3.down*.55f;floor.transform.localScale=new Vector3(32f,1f,32f);floor.GetComponent<Renderer>().material=stone;
   Wall("Muro norte",new Vector3(0f,-32.5f,15.5f),new Vector3(32f,5f,1f),stone);
   Wall("Muro sur",new Vector3(0f,-32.5f,-15.5f),new Vector3(32f,5f,1f),stone);
   Wall("Muro este",new Vector3(15.5f,-32.5f,0f),new Vector3(1f,5f,32f),stone);
   Wall("Muro oeste",new Vector3(-15.5f,-32.5f,0f),new Vector3(1f,5f,32f),stone);
   for(int i=0;i<4;i++){
    float x=i%2==0?-10f:10f;float z=i<2?-9f:8f;
    Wall("Pilar antiguo",new Vector3(x,-33f,z),new Vector3(1.5f,4f,1.5f),trim);
   }
   AddLight(new Vector3(-10f,-31f,0f),new Color(.38f,.48f,1f));
   AddLight(new Vector3(10f,-31f,0f),new Color(.55f,.28f,1f));
   AddLight(new Vector3(0f,-31f,-12f),new Color(.35f,.4f,1f));
  }
  private void CreateGuardian(Transform player){
   var boss=GameObject.CreatePrimitive(PrimitiveType.Capsule);boss.name="Guardián del Santuario";boss.transform.position=new Vector3(0f,-33.45f,-5.5f);boss.transform.localScale=new Vector3(3.1f,3.6f,3.1f);
   var mat=MakeMaterial(new Color(.24f,.12f,.39f));boss.GetComponent<Renderer>().material=mat;
   boss.AddComponent<EnemyAI>().Configure(player,true,2.15f,22f,28f,900f,2);
  }
  private void CreateTreasure(){
   var chest=new GameObject("Tesoro del Santuario");chest.transform.position=new Vector3(0f,-34.45f,-11.5f);
   var wood=MakeMaterial(new Color(.25f,.12f,.07f));var gold=MakeMaterial(new Color(.78f,.57f,.16f));var glow=MakeMaterial(new Color(.15f,.72f,1f));
   var body=GameObject.CreatePrimitive(PrimitiveType.Cube);body.name="Cofre sellado";body.transform.SetParent(chest.transform,false);body.transform.localPosition=new Vector3(0f,.55f,0f);body.transform.localScale=new Vector3(2f,1.1f,1.35f);body.GetComponent<Renderer>().material=wood;
   body.AddComponent<ResourceNode>().Configure(ResourceType.Crystal,8,"shadow_sanctum_treasure_v1");
   var lid=GameObject.CreatePrimitive(PrimitiveType.Cube);lid.transform.SetParent(chest.transform,false);lid.transform.localPosition=new Vector3(0f,1.2f,0f);lid.transform.localScale=new Vector3(2.05f,.25f,1.4f);lid.GetComponent<Renderer>().material=wood;Destroy(lid.GetComponent<Collider>());
   var band=GameObject.CreatePrimitive(PrimitiveType.Cube);band.transform.SetParent(chest.transform,false);band.transform.localPosition=new Vector3(0f,.65f,-.69f);band.transform.localScale=new Vector3(.18f,1f,.06f);band.GetComponent<Renderer>().material=gold;Destroy(band.GetComponent<Collider>());
   var gem=GameObject.CreatePrimitive(PrimitiveType.Sphere);gem.transform.SetParent(chest.transform,false);gem.transform.localPosition=new Vector3(0f,1.48f,0f);gem.transform.localScale=Vector3.one*.42f;gem.GetComponent<Renderer>().material=glow;Destroy(gem.GetComponent<Collider>());
  }
  private void CreatePortal(string title,Vector3 position,Vector3 destination,string label){
   var portal=new GameObject(title);portal.transform.position=position;
   var trigger=portal.AddComponent<BoxCollider>();trigger.isTrigger=true;trigger.size=new Vector3(2.8f,3.2f,2f);
   portal.AddComponent<DungeonPortal>().Configure(destination,label);
   var frame=MakeMaterial(new Color(.25f,.55f,.9f));
   for(int side=-1;side<=1;side+=2)Wall("Marco del portal",position+new Vector3(side*1.35f,0f,0f),new Vector3(.18f,3.1f,.22f),frame);
   Wall("Dintel del portal",position+Vector3.up*1.55f,new Vector3(2.85f,.18f,.22f),frame);
  }
  private void Wall(string title,Vector3 position,Vector3 scale,Material material){
   var part=GameObject.CreatePrimitive(PrimitiveType.Cube);part.name=title;part.transform.position=position;part.transform.localScale=scale;part.GetComponent<Renderer>().material=material;
  }
  private void AddLight(Vector3 position,Color color){
   var go=new GameObject("Luz azul del santuario");go.transform.position=position;var light=go.AddComponent<Light>();light.type=LightType.Point;light.color=color;light.range=13f;light.intensity=2.1f;
  }
  private Material MakeMaterial(Color color){var shader=Shader.Find("Universal Render Pipeline/Lit");if(shader==null)shader=Shader.Find("Standard");var material=new Material(shader);material.color=color;return material;}
 }
 public sealed class DungeonPortal : MonoBehaviour {
  private Vector3 destination;private string label="";private float nextUse;
  public void Configure(Vector3 target,string prompt){destination=target;label=prompt;}
  private void OnTriggerEnter(Collider other){
   if(Time.time<nextUse)return;
   var controller=other.GetComponentInParent<ThirdPersonController>();if(controller==null)return;
   var character=controller.GetComponent<CharacterController>();if(character!=null)character.enabled=false;
   controller.transform.position=destination;controller.transform.rotation=Quaternion.Euler(0f,180f,0f);
   if(character!=null)character.enabled=true;
   nextUse=Time.time+1.25f;
  }
  private void OnGUI(){
   if(Camera.main==null)return;
   GUI.depth=0;
   if(Vector3.Distance(Camera.main.transform.position,transform.position)>8f)return;
   GUI.Box(new Rect((Screen.width-230f)*.5f,Screen.height*.78f,230f,30f),label);
  }
 }
}