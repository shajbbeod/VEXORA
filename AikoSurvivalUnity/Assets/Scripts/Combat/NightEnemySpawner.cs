using UnityEngine;
namespace AikoSurvival {
 public sealed class NightEnemySpawner : MonoBehaviour {
  [SerializeField] private int enemiesPerWave=3;
  private Transform player; private DayNightCycle cycle; private bool waveSpawned; private int lastWaveDay;
  public void Configure(Transform target,DayNightCycle dayNight){player=target;cycle=dayNight;}
  private void Update(){
   if(player==null||cycle==null)return;
   if(!cycle.IsNight){waveSpawned=false;return;}
   if(waveSpawned||lastWaveDay==cycle.DayNumber)return;
   waveSpawned=true;lastWaveDay=cycle.DayNumber;
   int waveSize=Mathf.Clamp(enemiesPerWave+cycle.DayNumber-1,3,8);
   for(int i=0;i<waveSize;i++){
    Vector2 offset=Random.insideUnitCircle.normalized*Random.Range(13f,19f);
    Vector3 point=player.position+new Vector3(offset.x,0f,offset.y);
    bool elite=i==waveSize-1;
    bool boss=elite&&cycle.DayNumber>=2;
    var enemy=GameObject.CreatePrimitive(elite?PrimitiveType.Sphere:PrimitiveType.Capsule);
    enemy.name=boss?"Acechador alfa nocturno":elite?"Entidad de la oscuridad":"Depredador nocturno";
    enemy.transform.position=new Vector3(point.x,1f,point.z);
    enemy.transform.localScale=elite?new Vector3(1.7f,1.7f,1.7f):new Vector3(.9f,1.25f,.9f);
    var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=elite?new Color(.04f,.03f,.12f):new Color(.22f,.08f,.30f);
    enemy.GetComponent<Renderer>().material=mat;
    float scaling=1f+(cycle.DayNumber-1)*.12f;
    enemy.AddComponent<EnemyAI>().Configure(player,boss,elite?2.8f*scaling:3.5f*scaling,elite?13f*scaling:9f*scaling,24f,elite?135f*scaling:75f*scaling);
   }
  }
 }
}