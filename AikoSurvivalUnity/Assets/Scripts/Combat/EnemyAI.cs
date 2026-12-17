using UnityEngine;
namespace AikoSurvival {
 public sealed class EnemyAI : MonoBehaviour {
  [SerializeField] private float detectionRange=15f,attackRange=1.8f,moveSpeed=2.6f,attackDamage=7f,attackCooldown=1.35f,roamRadius=7f;
  private Transform target; private SurvivalVitals targetVitals; private EnemyHealth health;
  private Vector3 home,destination; private float nextAttack,nextRoam,attackWindup; private bool boss,attackPending; private int archetype; private Renderer visual; private Color baseColor=Color.white;
  public void Configure(Transform player,bool isBoss,float speed,float damage,float range,float hp,int enemyArchetype=0){
   target=player;targetVitals=player!=null?player.GetComponent<SurvivalVitals>():null;boss=isBoss;
   moveSpeed=speed;attackDamage=damage;detectionRange=range;archetype=Mathf.Clamp(enemyArchetype,0,2);attackRange=archetype==1?1.65f:archetype==2?2.15f:1.8f;attackCooldown=archetype==1?.92f:archetype==2?1.85f:1.35f;health=GetComponent<EnemyHealth>();
   if(health==null)health=gameObject.AddComponent<EnemyHealth>();
   health.Configure(hp);if(GetComponent<EnemyHealthBar>()==null)gameObject.AddComponent<EnemyHealthBar>();visual=GetComponent<Renderer>();if(visual!=null)baseColor=visual.material.color;home=transform.position;PickDestination();
  }
  private void Update(){
   if(target==null||targetVitals==null||targetVitals.Health<=0f)return;
   float distance=Vector3.Distance(transform.position,target.position);
   float phaseBoost=1f;
   if(boss&&health!=null&&health.Health<=health.MaxHealth*.5f)phaseBoost=1.45f;
   bool seesPlayer=distance<=detectionRange;
   if(seesPlayer){
    Vector3 flat=target.position-transform.position;flat.y=0f;
    if(flat.sqrMagnitude>.01f)transform.rotation=Quaternion.Slerp(transform.rotation,Quaternion.LookRotation(flat),8f*Time.deltaTime);
    if(distance>attackRange)MoveToward(target.position,moveSpeed*phaseBoost);
    else if(!attackPending&&Time.time>=nextAttack){attackPending=true;attackWindup=archetype==1?.24f:archetype==2?.62f:.38f;nextAttack=Time.time+attackCooldown/phaseBoost;if(visual!=null)visual.material.color=new Color(1f,.28f,.12f);}
   } else {
    if(Time.time>=nextRoam||Vector3.Distance(transform.position,destination)<.8f)PickDestination();
    MoveToward(destination,moveSpeed*.42f);
   }
  }
  private void LateUpdate(){
   if(!attackPending)return;attackWindup-=Time.deltaTime;
   if(attackWindup<=0f){attackPending=false;if(visual!=null)visual.material.color=baseColor;if(target!=null&&targetVitals!=null&&Vector3.Distance(transform.position,target.position)<=attackRange+0.35f)targetVitals.Damage(attackDamage*(boss&&health!=null&&health.Health<=health.MaxHealth*.5f?1.35f:1f));}
  }
  private void MoveToward(Vector3 point,float speed){
   Vector3 flat=point-transform.position;flat.y=0f;
   if(flat.sqrMagnitude>.04f)transform.position+=flat.normalized*speed*Time.deltaTime;
  }
  private void PickDestination(){
   Vector2 offset=Random.insideUnitCircle*roamRadius;destination=home+new Vector3(offset.x,0f,offset.y);nextRoam=Time.time+Random.Range(3f,6f);
  }
 }
}