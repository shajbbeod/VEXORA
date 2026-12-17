using UnityEngine;
namespace AikoSurvival {
 public sealed class EnemyAI : MonoBehaviour {
  [SerializeField] private float detectionRange=15f,attackRange=1.8f,moveSpeed=2.6f,attackDamage=7f,attackCooldown=1.35f,roamRadius=7f;
  [Header("Obstacle avoidance")]
  [SerializeField] private float obstacleCheckDistance=2.2f,obstacleRadius=.42f,steeringStrength=2.4f;
  private Transform target; private SurvivalVitals targetVitals; private EnemyHealth health;
  private Vector3 home,destination; private float nextAttack,nextRoam,attackWindup; private bool boss,attackPending; private bool pendingBossHeavy; private int bossPatternIndex; private int archetype; private Renderer visual; private Color baseColor=Color.white; private GameObject bossWarning; private float bossSlamRadius=3.8f; private bool pendingBossSlam;
  public void Configure(Transform player,bool isBoss,float speed,float damage,float range,float hp,int enemyArchetype=0){
   target=player;targetVitals=player!=null?player.GetComponent<SurvivalVitals>():null;boss=isBoss;
   moveSpeed=speed;attackDamage=damage;detectionRange=range;archetype=Mathf.Clamp(enemyArchetype,0,2);attackRange=archetype==1?1.65f:archetype==2?2.15f:1.8f;attackCooldown=archetype==1?.92f:archetype==2?1.85f:1.35f;health=GetComponent<EnemyHealth>();
   if(health==null)health=gameObject.AddComponent<EnemyHealth>();
   health.Configure(hp,boss);if(GetComponent<EnemyHealthBar>()==null)gameObject.AddComponent<EnemyHealthBar>();visual=GetComponent<Renderer>();if(visual!=null)baseColor=visual.material.color; if(boss)CreateBossWarning(); home=transform.position;PickDestination();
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
    else if(!attackPending&&Time.time>=nextAttack){attackPending=true;bool bossPhaseTwo=boss&&health!=null&&health.Health<=health.MaxHealth*.5f;pendingBossSlam=bossPhaseTwo&&bossPatternIndex%2==0;pendingBossHeavy=bossPhaseTwo&&!pendingBossSlam;if(bossPhaseTwo)bossPatternIndex++;attackWindup=pendingBossSlam?1.05f:pendingBossHeavy?.78f:archetype==1?.24f:archetype==2?.62f:.38f;nextAttack=Time.time+attackCooldown/phaseBoost;if(visual!=null)visual.material.color=pendingBossSlam?new Color(.65f,.12f,.9f):pendingBossHeavy?new Color(1f,.55f,.08f):new Color(1f,.28f,.12f);if(pendingBossSlam&&bossWarning!=null)bossWarning.SetActive(true);}
   } else {
    if(Time.time>=nextRoam||Vector3.Distance(transform.position,destination)<.8f)PickDestination();
    MoveToward(destination,moveSpeed*.42f);
   }
  }
  private void LateUpdate(){
   if(!attackPending)return;attackWindup-=Time.deltaTime;
   if(attackWindup<=0f){attackPending=false;if(visual!=null)visual.material.color=baseColor;if(bossWarning!=null)bossWarning.SetActive(false);if(target!=null&&targetVitals!=null){float hitDistance=Vector3.Distance(transform.position,target.position);bool hit=pendingBossSlam?hitDistance<=bossSlamRadius:pendingBossHeavy?hitDistance<=attackRange+1.15f:hitDistance<=attackRange+.35f;if(hit)targetVitals.Damage(attackDamage*(pendingBossSlam?1.55f:pendingBossHeavy?1.7f:boss&&health!=null&&health.Health<=health.MaxHealth*.5f?1.35f:1f));}pendingBossSlam=false;pendingBossHeavy=false;}
  }
  private void CreateBossWarning(){
   bossWarning=GameObject.CreatePrimitive(PrimitiveType.Cylinder);bossWarning.name="Boss Slam Warning";bossWarning.transform.SetParent(transform);bossWarning.transform.localPosition=new Vector3(0f,.035f,0f);bossWarning.transform.localRotation=Quaternion.identity;bossWarning.transform.localScale=new Vector3(bossSlamRadius*2f,.025f,bossSlamRadius*2f);Collider col=bossWarning.GetComponent<Collider>();if(col!=null)Destroy(col);Renderer ring=bossWarning.GetComponent<Renderer>();if(ring!=null){ring.material.color=new Color(.8f,.12f,1f,1f);}bossWarning.SetActive(false);
  }
  private void MoveToward(Vector3 point,float speed){
   Vector3 flat=point-transform.position;flat.y=0f;
   if(flat.sqrMagnitude<=.04f)return;
   Vector3 desired=flat.normalized;
   Vector3 origin=transform.position+Vector3.up*.65f;
   if(Physics.SphereCast(origin,obstacleRadius,desired,out RaycastHit hit,obstacleCheckDistance,Physics.DefaultRaycastLayers,QueryTriggerInteraction.Ignore)
      && hit.transform!=target && !hit.transform.IsChildOf(target)){
    Vector3 left=Quaternion.Euler(0f,-55f,0f)*desired;
    Vector3 right=Quaternion.Euler(0f,55f,0f)*desired;
    bool leftBlocked=Physics.SphereCast(origin,obstacleRadius,left,out _,obstacleCheckDistance,Physics.DefaultRaycastLayers,QueryTriggerInteraction.Ignore);
    bool rightBlocked=Physics.SphereCast(origin,obstacleRadius,right,out _,obstacleCheckDistance,Physics.DefaultRaycastLayers,QueryTriggerInteraction.Ignore);
    if(!leftBlocked&&!rightBlocked)desired=(left+right).normalized;
    else if(!leftBlocked)desired=left;
    else if(!rightBlocked)desired=right;
    else desired=Vector3.zero;
   }
   if(desired.sqrMagnitude>.01f){
    Quaternion face=Quaternion.LookRotation(desired,Vector3.up);
    transform.rotation=Quaternion.Slerp(transform.rotation,face,steeringStrength*Time.deltaTime);
    transform.position+=desired.normalized*speed*Time.deltaTime;
   }
  }
  private void PickDestination(){
   Vector2 offset=Random.insideUnitCircle*roamRadius;destination=home+new Vector3(offset.x,0f,offset.y);nextRoam=Time.time+Random.Range(3f,6f);
  }
 }
}