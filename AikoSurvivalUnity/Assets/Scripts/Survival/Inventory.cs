using System;
using UnityEngine;

namespace AikoSurvival {
 public enum ResourceType { Wood, Stone, Fiber }

 public sealed class Inventory : MonoBehaviour {
  [SerializeField] private int wood;
  [SerializeField] private int stone;
  [SerializeField] private int fiber;
  public event Action Changed;
  public int Count(ResourceType type){
   switch(type){case ResourceType.Wood:return wood;case ResourceType.Stone:return stone;case ResourceType.Fiber:return fiber;default:return 0;}
  }
  public void Add(ResourceType type,int amount){
   amount=Mathf.Max(0,amount);if(amount==0)return;
   switch(type){case ResourceType.Wood:wood+=amount;break;case ResourceType.Stone:stone+=amount;break;case ResourceType.Fiber:fiber+=amount;break;}
   Changed?.Invoke();
  }
  public bool Spend(ResourceType type,int amount){
   amount=Mathf.Max(0,amount);if(Count(type)<amount)return false;
   switch(type){case ResourceType.Wood:wood-=amount;break;case ResourceType.Stone:stone-=amount;break;case ResourceType.Fiber:fiber-=amount;break;}
   Changed?.Invoke();return true;
  }
  public void SetCounts(int newWood,int newStone,int newFiber){
   wood=Mathf.Max(0,newWood);stone=Mathf.Max(0,newStone);fiber=Mathf.Max(0,newFiber);Changed?.Invoke();
  }
 }
}