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
   int waveSize=Mathf.Clamp(enemiesPerWave+cycle.DayNumber-1,3,8);
   int alive=FindObjectsOfType<EnemyAI>().Length;
   int spawnCount=Mathf.Min(waveSize,Mathf.Max(0,maxAliveEnemies-alive));
   if(spawnCount<=0)return;
   for(int i=0;i<spawnCount;i++){
    Vector2 offset=Random.insideUnitCircle.normalized*Random.Range(13f,19f);
    Vector3 point=player.position+new Vector3(offset.x,0f,offset.y);
    bool elite=i==spawnCount-1 && cycle.DayNumber>=2;
    bool boss=elite&&cycle.DayNumber>=2;
    int archetype=elite?2:i%3;
    PrimitiveType shape=elite?PrimitiveType.Sphere:archetype==2?PrimitiveType.Cube:PrimitiveType.Capsule;
    var enemy=GameObject.CreatePrimitive(shape);
    enemy.name=boss?"Acechador alfa nocturno":elite?"Entidad de la oscuridad":archetype==1?"Acechador veloz":archetype==2?"Bruto nocturno":"Depredador nocturno";
    enemy.transform.position=new Vector3(point.x,1f,point.z);
    enemy.transform.localScale=elite?new Vector3(1.7f,1.7f,1.7f):archetype==2?new Vector3(1.25f,1.15f,1.1f):archetype==1?new Vector3(.72f,1.05f,.72f):new Vector3(.9f,1.25f,.9f);
    var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));
    mat.color=elite?new Color(.04f,.03f,.12f):archetype==1?new Color(.55f,.12f,.34f):archetype==2?new Color(.16f,.12f,.1f):new Color(.22f,.08f,.30f);
    enemy.GetComponent<Renderer>().material=mat;
    float scaling=1f+(cycle.DayNumber-1)*.12f;
    float speed=elite?2.8f:archetype==1?4.6f:archetype==2?2.35f:3.5f;
    float damage=elite?13f:archetype==1?7f:archetype==2?15f:9f;
    float hp=elite?135f:archetype==1?48f:archetype==2?118f:75f;
    enemy.AddComponent<EnemyAI>().Configure(player,boss,speed*scaling,damage*scaling,24f,hp*scaling,archetype);
   }
  }
 }
}