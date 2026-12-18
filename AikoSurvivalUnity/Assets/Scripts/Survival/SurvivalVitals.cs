using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalVitals : MonoBehaviour {
  [SerializeField] private float maxHealth=100f,maxStamina=100f,staminaDrain=18f,staminaRecovery=12f;
  [SerializeField] private float maxHunger=100f,maxThirst=100f,hungerDrainPerMinute=1.2f,thirstDrainPerMinute=1.8f;
  public float Health {get;private set;} public float Stamina {get;private set;}
  public float Hunger {get;private set;} public float Thirst {get;private set;} public bool IsDead=>Health<=0f;
  public float MaxHunger=>maxHunger;public float MaxThirst=>maxThirst;public float MaxStamina=>maxStamina+(GetComponent<SurvivalProgression>()!=null?GetComponent<SurvivalProgression>().EnduranceBonus:0f);
  private ThirdPersonController movement;private float survivalTick;
  private void Awake(){Health=maxHealth;Stamina=maxStamina;Hunger=maxHunger;Thirst=maxThirst;movement=GetComponent<ThirdPersonController>();}
  private void Update(){
   if(IsDead)return;
   bool running=movement!=null&&movement.RunHeld&&movement.MoveInput.sqrMagnitude>.05f;
   Stamina=Mathf.Clamp(Stamina+(running?-staminaDrain:staminaRecovery)*Time.deltaTime,0,MaxStamina);
   if(movement!=null&&Stamina<=.1f)movement.RunHeld=false;
   Hunger=Mathf.Max(0,Hunger-hungerDrainPerMinute*Time.deltaTime/60f);
   Thirst=Mathf.Max(0,Thirst-thirstDrainPerMinute*Time.deltaTime/60f);
   survivalTick+=Time.deltaTime;if(survivalTick>=5f){survivalTick=0;if(Hunger<=0||Thirst<=0)Damage(1f);}
  }
  public bool TrySpendStamina(float amount){if(IsDead)return false;amount=Mathf.Max(0f,amount);if(Stamina<amount)return false;Stamina=Mathf.Max(0f,Stamina-amount);return true;}
  public void Damage(float amount){if(IsDead)return;Health=Mathf.Max(0,Health-Mathf.Max(0,amount));}
  public void Restore(float amount){Health=Mathf.Min(maxHealth,Health+Mathf.Max(0,amount));}
  public void Eat(float amount){Hunger=Mathf.Min(maxHunger,Hunger+Mathf.Max(0,amount));}
  public void Drink(float amount){Thirst=Mathf.Min(maxThirst,Thirst+Mathf.Max(0,amount));}
  public void SetSurvival(float health,float stamina,float hunger,float thirst){Health=Mathf.Clamp(health,0,maxHealth);Stamina=Mathf.Clamp(stamina,0,MaxStamina);Hunger=Mathf.Clamp(hunger,0,maxHunger);Thirst=Mathf.Clamp(thirst,0,maxThirst);}
 }
}