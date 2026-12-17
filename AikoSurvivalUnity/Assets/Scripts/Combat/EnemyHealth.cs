using UnityEngine;
using System;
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
   if(Health<=0f){DropCrystalReward();Destroy(gameObject);}
  }
  private void DropCrystalReward(){
   var reward=GameObject.CreatePrimitive(PrimitiveType.Crystal);
   reward.name="Recompensa de enemigo";reward.transform.position=transform.position+Vector3.up*.35f;reward.transform.localScale=Vector3.one*.7f;
   var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.18f,.82f,1f);reward.GetComponent<Renderer>().material=mat;
   var node=reward.AddComponent<ResourceNode>();node.Configure(ResourceType.Crystal,1,"enemy_reward_"+Guid.NewGuid().ToString("N"));
  }
 }
}