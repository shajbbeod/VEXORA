using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalVitals : MonoBehaviour {
  [SerializeField] private float maxHealth=100f,maxStamina=100f,staminaDrain=18f,staminaRecovery=12f;
  public float Health {get;private set;} public float Stamina {get;private set;}
  private ThirdPersonController movement;
  private void Awake(){Health=maxHealth;Stamina=maxStamina;movement=GetComponent<ThirdPersonController>();}
  private void Update(){bool running=movement!=null&&movement.RunHeld&&movement.MoveInput.sqrMagnitude>.05f;Stamina=Mathf.Clamp(Stamina+(running?-staminaDrain:staminaRecovery)*Time.deltaTime,0,maxStamina);if(movement!=null&&Stamina<=0.1f)movement.RunHeld=false;}
  public void Damage(float amount){Health=Mathf.Max(0,Health-Mathf.Max(0,amount));}
  public void Restore(float amount){Health=Mathf.Min(maxHealth,Health+Mathf.Max(0,amount));}
 }
}