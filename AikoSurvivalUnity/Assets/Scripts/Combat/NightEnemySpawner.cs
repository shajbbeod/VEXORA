using UnityEngine;
namespace AikoSurvival {
 public sealed class NightEnemySpawner : MonoBehaviour {
  [SerializeField] private int enemiesPerWave=3,maxAliveEnemies=22;
  private Transform player; private DayNightCycle cycle; private bool waveSpawned; private int lastWaveDay;
  public void Configure(Transform target,DayNightCycle dayNight){player=target;cycle=dayNight;}
  private void Update(){
   if(player==null||cycle==null)return;
   if(!cycle.IsNight){waveSpawned=false;return;}
   if(waveSpawned||lastWaveDay==cycle.DayNumber)return;
   waveSpawned=true;lastWaveDay=cycle.DayNumber;
   int day=Mathf.Max(1,cycle.DayNumber);
   int waveSize=Mathf.Clamp(enemiesPerWave+day-1,3,8);
   int alive=FindObjectsOfType<EnemyAI>().Length;
   int spawnCount=Mathf.Min(waveSize,Mathf.Max(0,maxAliveEnemies-alive));
   if(spawnCount<=0)return;
   for(int i=0;i<spawnCount;i++){
    Vector2 offset=Random.insideUnitCircle.normalized*Random.Range(13f,19f);
    Vector3 point=player.position+new Vector3(offset.x,0f,offset.y);
    bool elite=i==spawnCount-1 && day>=2;
    bool boss=elite&&day>=3&&day%3==0;
    int archetype=elite?2:i%3;
    PrimitiveType shape=elite?PrimitiveType.Sphere:archetype==2?PrimitiveType.Cube:PrimitiveType.Capsule;
    var enemy=GameObject.CreatePrimitive(shape);
    enemy.name=boss?"Acechador alfa nocturno":elite?"Entidad de la oscuridad":archetype==1?"Acechador veloz":archetype==2?"Bruto nocturno":"Depredador nocturno";
    enemy.transform.position=new Vector3(point.x,1f,point.z);
    enemy.transform.localScale=elite?new Vector3(1.7f,1.7f,1.7f):archetype==2?new Vector3(1.25f,1.15f,1.1f):archetype==1?new Vector3(.72f,1.05f,.72f):new Vector3(.9f,1.25f,.9f);
    var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));
    mat.color=elite?new Color(.04f,.03f,.12f):archetype==1?new Color(.55f,.12f,.34f):archetype==2?new Color(.16f,.12f,.1f):new Color(.22f,.08f,.30f);
    enemy.GetComponent<Renderer>().material=mat;
    if(elite)CreateRankVisuals(enemy,boss);
    float scaling=Mathf.Min(2.5f,1f+(day-1)*.12f);
    if(boss)scaling*=1.2f;
    float speed=boss?3.05f:elite?2.8f:archetype==1?4.6f:archetype==2?2.35f:3.5f;
    float damage=boss?16f:elite?13f:archetype==1?7f:archetype==2?15f:9f;
    float hp=boss?210f:elite?135f:archetype==1?48f:archetype==2?118f:75f;
    enemy.AddComponent<EnemyAI>().Configure(player,boss,speed*scaling,damage*scaling,24f,hp*scaling,archetype);
   }
  }

  private void CreateRankVisuals(GameObject enemy,bool boss){
   Color rankColor=boss?new Color(.72f,.12f,1f):new Color(.08f,.85f,1f);
   var ring=GameObject.CreatePrimitive(PrimitiveType.Cylinder);
   ring.name=boss?"Aura del jefe":"Marca de élite";
   ring.transform.SetParent(enemy.transform);
   ring.transform.localPosition=new Vector3(0f,-.88f,0f);
   ring.transform.localRotation=Quaternion.identity;
   ring.transform.localScale=new Vector3(boss?2.25f:1.85f,.025f,boss?2.25f:1.85f);
   var ringCollider=ring.GetComponent<Collider>();if(ringCollider!=null)Destroy(ringCollider);
   var ringMaterial=new Material(Shader.Find("Universal Render Pipeline/Lit"));ringMaterial.color=rankColor;ring.GetComponent<Renderer>().material=ringMaterial;
   if(!boss)return;
   for(int i=0;i<3;i++){
    float angle=i*Mathf.PI*2f/3f;
    var shard=GameObject.CreatePrimitive(PrimitiveType.Cube);
    shard.name="Fragmento de corona del jefe";
    shard.transform.SetParent(enemy.transform);
    shard.transform.localPosition=new Vector3(Mathf.Cos(angle)*.78f,.95f,Mathf.Sin(angle)*.78f);
    shard.transform.localRotation=Quaternion.Euler(0f,-angle*Mathf.Rad2Deg,35f);
    shard.transform.localScale=new Vector3(.22f,.72f,.22f);
    var shardCollider=shard.GetComponent<Collider>();if(shardCollider!=null)Destroy(shardCollider);
    var shardMaterial=new Material(Shader.Find("Universal Render Pipeline/Lit"));shardMaterial.color=rankColor;shard.GetComponent<Renderer>().material=shardMaterial;
   }
  }
 }
}