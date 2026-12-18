using UnityEngine;
namespace AikoSurvival {
 public sealed class PlayerInteractor : MonoBehaviour {
  [SerializeField] private float gatherDistance=3.2f;
  [SerializeField] private Camera viewCamera;
  private Inventory inventory;
  private SurvivalVitals vitals;
  private WorldSave save;
  private void Awake(){inventory=GetComponent<Inventory>();vitals=GetComponent<SurvivalVitals>();save=GetComponent<WorldSave>();if(viewCamera==null&&Camera.main!=null)viewCamera=Camera.main;}
  public bool EatBerries(){if(vitals==null||inventory==null||!inventory.Spend(ResourceType.Berries,1))return false;vitals.Eat(25f);vitals.Restore(4f);if(save!=null)save.Save();return true;}
  public bool DrinkWater(){if(vitals==null||inventory==null||!inventory.Spend(ResourceType.Water,1))return false;vitals.Drink(35f);if(save!=null)save.Save();return true;}
  public bool Gather(){
   if(inventory==null)return false;
   ResourceNode target=null;
   if(viewCamera!=null&&Physics.Raycast(viewCamera.transform.position,viewCamera.transform.forward,out var hit,gatherDistance))target=hit.collider.GetComponentInParent<ResourceNode>();
   if(target==null){var nodes=FindObjectsOfType<ResourceNode>();float best=gatherDistance;foreach(var node in nodes){if(node==null||!node.gameObject.activeInHierarchy)continue;float d=Vector3.Distance(transform.position,node.transform.position);if(d<best){best=d;target=node;}}}
   if(target==null)return false;
   int multiplier=1;
   if(target.Type==ResourceType.Wood)multiplier=inventory.Count(CraftedItem.IronAxe)>0?3:(inventory.Count(CraftedItem.Axe)>0?2:1);
   if(target.Type==ResourceType.Stone||target.Type==ResourceType.Iron||target.Type==ResourceType.Crystal)multiplier=inventory.Count(CraftedItem.IronPickaxe)>0?3:(inventory.Count(CraftedItem.Pickaxe)>0?2:1);
   var progression=GetComponent<SurvivalProgression>();if(progression!=null)multiplier+=progression.ForagingBonus;\n   int amount=target.Gather(multiplier);if(amount<=0)return false;
   inventory.Add(target.Type,amount);
   var quests=GetComponent<SurvivalQuestTracker>();if(quests!=null)quests.RegisterGather(target.Type,amount);
   var progression=GetComponent<SurvivalProgression>();if(progression!=null)progression.AwardGatherXP(amount);
   if(save!=null)save.Save();return true;
  }
 }
}