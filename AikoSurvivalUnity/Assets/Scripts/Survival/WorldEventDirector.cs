using UnityEngine;

namespace AikoSurvival {
 public sealed class WorldEventDirector : MonoBehaviour {
  private DayNightCycle cycle;
  private int lastDay;
  private GameObject activeMarker;
  private float noticeUntil;
  private string notice="";
  private readonly Vector3[] eventSites={
   new Vector3(2f,0f,34f),
   new Vector3(34f,0f,-25f),
   new Vector3(-34f,0f,-22f)
  };
  public void Configure(DayNightCycle dayNight){
   cycle=dayNight;
   lastDay=cycle!=null?cycle.DayNumber:1;
   SpawnDailyEvent(lastDay);
  }
  private void Update(){
   if(cycle==null)return;
   if(cycle.DayNumber!=lastDay){
    lastDay=cycle.DayNumber;
    SpawnDailyEvent(lastDay);
   }
  }
  private void SpawnDailyEvent(int day){
   if(activeMarker!=null)Destroy(activeMarker);
   int site=(day-1)%eventSites.Length;
   bool crystalEvent=day%2==1;
   Vector3 center=eventSites[site];
   activeMarker=new GameObject("Evento del mundo - "+(crystalEvent?"Anomalia cristalina":"Manantial silvestre"));
   activeMarker.transform.position=center;
   var ring=GameObject.CreatePrimitive(PrimitiveType.Cylinder);
   ring.name="Zona de evento";ring.transform.SetParent(activeMarker.transform,false);
   ring.transform.localPosition=new Vector3(0f,.035f,0f);
   ring.transform.localScale=new Vector3(7f,.07f,7f);
   var ringCollider=ring.GetComponent<Collider>();if(ringCollider!=null)Destroy(ringCollider);
   var ringMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));
   ringMat.color=crystalEvent?new Color(.12f,.62f,.95f):new Color(.28f,.78f,.32f);
   ring.GetComponent<Renderer>().material=ringMat;
   for(int i=0;i<3;i++){
    float angle=i*Mathf.PI*2f/3f;
    Vector3 offset=new Vector3(Mathf.Cos(angle)*2.5f,.65f,Mathf.Sin(angle)*2.5f);
    var node=GameObject.CreatePrimitive(crystalEvent?PrimitiveType.Cube:PrimitiveType.Sphere);
    node.name=crystalEvent?"Cristal de anomalia":"Planta silvestre rara";
    node.transform.SetParent(activeMarker.transform,false);
    node.transform.localPosition=offset;
    node.transform.localScale=crystalEvent?new Vector3(.65f,1.35f,.65f):new Vector3(.9f,.8f,.9f);
    node.GetComponent<Renderer>().material=ringMat;
    node.AddComponent<ResourceNode>().Configure(crystalEvent?ResourceType.Crystal:ResourceType.Berries,crystalEvent?2:3,"world_event_"+day+"_"+i);
   }
   notice=crystalEvent?"¡Evento: anomalia cristalina! Busca la zona azul.":"¡Evento: manantial silvestre! Busca la zona verde.";
   noticeUntil=Time.time+9f;
  }
  private void OnGUI(){
   if(Time.time>noticeUntil)return;
   GUI.depth=1;
   float width=Mathf.Min(390f,Screen.width*.78f);
   GUI.Box(new Rect((Screen.width-width)*.5f,Screen.height*.18f,width,38f),notice);
  }
 }
}