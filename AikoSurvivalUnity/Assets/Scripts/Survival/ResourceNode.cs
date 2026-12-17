using UnityEngine;
namespace AikoSurvival {
 public sealed class ResourceNode : MonoBehaviour {
  [SerializeField] private ResourceType resourceType=ResourceType.Wood;
  [SerializeField] private int amount=3;
  public ResourceType Type=>resourceType;
  public int Gather(){int n=Mathf.Max(0,amount);amount=0;gameObject.SetActive(false);return n;}
  public void Configure(ResourceType type,int count){resourceType=type;amount=Mathf.Max(1,count);}
 }
}