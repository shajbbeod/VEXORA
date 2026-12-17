using System.Collections.Generic;
using UnityEngine;

namespace AikoSurvival {
 public sealed class ResourceNode : MonoBehaviour {
  private const string CollectedKey="AIKO3D_COLLECTED_NODES_V1";
  [SerializeField] private ResourceType resourceType=ResourceType.Wood;
  [SerializeField] private int amount=3;
  [SerializeField] private string nodeId="";
  private bool depleted;
  public ResourceType Type=>resourceType;
  public string NodeId=>nodeId;
  public int Gather(int yieldMultiplier=1){
   if(depleted||amount<=0)return 0;
   int result=amount*Mathf.Max(1,yieldMultiplier);amount=0;depleted=true;
   SaveCollectedId();gameObject.SetActive(false);return result;
  }
  public void Configure(ResourceType type,int count,string stableId){
   resourceType=type;amount=Mathf.Max(1,count);nodeId=stableId??"";
   depleted=IsCollected(nodeId);
   if(depleted)gameObject.SetActive(false);
  }
  private void SaveCollectedId(){
   if(string.IsNullOrEmpty(nodeId))return;
   var ids=ReadCollectedIds();if(ids.Add(nodeId)){PlayerPrefs.SetString(CollectedKey,string.Join("|",ids));PlayerPrefs.Save();}
  }
  private static bool IsCollected(string id){return !string.IsNullOrEmpty(id)&&ReadCollectedIds().Contains(id);}
  private static HashSet<string> ReadCollectedIds(){
   var ids=new HashSet<string>();string raw=PlayerPrefs.GetString(CollectedKey,"");
   if(!string.IsNullOrEmpty(raw))foreach(var id in raw.Split('|'))if(!string.IsNullOrEmpty(id))ids.Add(id);
   return ids;
  }
 }
}