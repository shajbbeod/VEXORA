using UnityEngine;
namespace AikoSurvival {
 public sealed class PlayerInteractor : MonoBehaviour {
  [SerializeField] private float gatherDistance=3.2f;
  [SerializeField] private Camera viewCamera;
  private Inventory inventory;
  private void Awake(){inventory=GetComponent<Inventory>();if(viewCamera==null&&Camera.main!=null)viewCamera=Camera.main;}
  public bool Gather(){
   if(inventory==null)return false;
   ResourceNode target=null;
   if(viewCamera!=null&&Physics.Raycast(viewCamera.transform.position,viewCamera.transform.forward,out var hit,gatherDistance))target=hit.collider.GetComponentInParent<ResourceNode>();
   if(target==null){var nodes=FindObjectsOfType<ResourceNode>();float best=gatherDistance;foreach(var node in nodes){if(node==null||!node.gameObject.activeInHierarchy)continue;float d=Vector3.Distance(transform.position,node.transform.position);if(d<best){best=d;target=node;}}}
   if(target==null)return false;
   int multiplier=1;
   if(target.Type==ResourceType.Wood&&inventory.Count(CraftedItem.Axe)>0)multiplier=2;
   if(target.Type==ResourceType.Stone&&inventory.Count(CraftedItem.Pickaxe)>0)multiplier=2;
   int amount=target.Gather(multiplier);if(amount<=0)return false;
   inventory.Add(target.Type,amount);return true;
  }
 }
}