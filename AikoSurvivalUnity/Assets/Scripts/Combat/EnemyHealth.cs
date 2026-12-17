using UnityEngine;
namespace AikoSurvival {
 public sealed class EnemyHealth : MonoBehaviour {
  [SerializeField] private float maxHealth=60f;
  public float Health {get;private set;}
  public float MaxHealth=>maxHealth;
  private void Awake(){Health=maxHealth;}
  public void Configure(float value){maxHealth=Mathf.Max(1f,value);Health=maxHealth;}
  public void TakeDamage(float amount){
   if(Health<=0f)return;
   Health=Mathf.Max(0f,Health-Mathf.Max(0f,amount));
   if(Health<=0f)Destroy(gameObject);
  }
 }
}