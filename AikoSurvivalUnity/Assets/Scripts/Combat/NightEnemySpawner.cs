using UnityEngine;
namespace AikoSurvival {
 public sealed class NightEnemySpawner : MonoBehaviour {
  [SerializeField] private int enemiesPerWave=3;
  private Transform player; private DayNightCycle cycle; private bool waveSpawned;
  public void Configure(Transform target,DayNightCycle dayNight){player=target;cycle=dayNight;}
  private void Update(){
   if(player==null||cycle==null)return;
   if(!cycle.IsNight){waveSpawned=false;return;}
   if(waveSpawned)return;
   waveSpawned=true;
   for(int i=0;i<enemiesPerWave;i++){
    Vector2 offset=Random.insideUnitCircle.normalized*Random.Range(13f,19f);
    Vector3 point=player.position+new Vector3(offset.x,0f,offset.y);
    var enemy=GameObject.CreatePrimitive(PrimitiveType.Capsule);
    enemy.name="Depredador nocturno";
    enemy.transform.position=new Vector3(point.x,1f,point.z);
    enemy.transform.localScale=new Vector3(.9f,1.25f,.9f);
    var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.22f,.08f,.30f);
    enemy.GetComponent<Renderer>().material=mat;
    enemy.AddComponent<EnemyAI>().Configure(player,false,3.5f,9f,24f,75f);
   }
  }
 }
}