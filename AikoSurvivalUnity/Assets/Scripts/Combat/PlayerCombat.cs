using UnityEngine;
namespace AikoSurvival {
 public sealed class PlayerCombat : MonoBehaviour {
  [SerializeField] private float attackRange=3.1f,attackDamage=24f,attackCooldown=.55f,attackAngle=105f;
  private float nextAttack;
  public bool Attack(){
   if(Time.time<nextAttack)return false;
   nextAttack=Time.time+attackCooldown;
   Vector3 forward=transform.forward;forward.y=0f;
   var enemies=FindObjectsOfType<EnemyHealth>();
   foreach(var enemy in enemies){
    if(enemy==null)continue;
    Vector3 to=enemy.transform.position-transform.position;to.y=0f;
    if(to.magnitude<=attackRange&&Vector3.Angle(forward,to)<=attackAngle*.5f)enemy.TakeDamage(attackDamage);
   }
   return true;
  }
 }
}