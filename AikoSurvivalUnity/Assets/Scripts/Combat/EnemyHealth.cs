using UnityEngine;
using System;
namespace AikoSurvival {
 public sealed class EnemyHealth : MonoBehaviour {
  [SerializeField] private float maxHealth=60f;
  private bool bossReward;
  public float Health {get;private set;}
  public float MaxHealth=>maxHealth;
  private void Awake(){Health=maxHealth;}
  public void Configure(float value,bool isBoss=false){maxHealth=Mathf.Max(1f,value);Health=maxHealth;bossReward=isBoss;}
  public void TakeDamage(float amount){
   if(Health<=0f)return;
   Health=Mathf.Max(0f,Health-Mathf.Max(0f,amount));
   if(Health<=0f){
    var quests=FindObjectOfType<SurvivalQuestTracker>();if(quests!=null)quests.RegisterEnemyDefeated(bossReward);
    var progression=FindObjectOfType<SurvivalProgression>();if(progression!=null)progression.AwardEnemyXP(bossReward);
    DropCrystalReward();Destroy(gameObject);
   }
  }
  private void DropCrystalReward(){
   var reward=GameObject.CreatePrimitive(PrimitiveType.Sphere);
   reward.name=bossReward?"Núcleo de recompensa del jefe":"Recompensa de enemigo";reward.transform.position=transform.position+Vector3.up*.35f;reward.transform.localScale=Vector3.one*(bossReward?1.05f:.7f);
   var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.18f,.82f,1f);reward.GetComponent<Renderer>().material=mat;
   var node=reward.AddComponent<ResourceNode>();node.Configure(ResourceType.Crystal,bossReward?5:1,"enemy_reward_"+Guid.NewGuid().ToString("N"));
  }
 }
}