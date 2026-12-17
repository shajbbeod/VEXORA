using System;
using UnityEngine;
namespace AikoSurvival {
 public enum ResourceType { Wood, Stone, Fiber, Berries, Water, Iron, Crystal }
 public enum CraftedItem { Axe, Pickaxe, Campfire, IronAxe, IronPickaxe }
 public sealed class Inventory : MonoBehaviour {
  [SerializeField] private int wood,stone,fiber,berries,water,iron,crystal,axes,pickaxes,campfires,ironAxes,ironPickaxes;
  public event Action Changed;
  public int Count(ResourceType type){switch(type){case ResourceType.Wood:return wood;case ResourceType.Stone:return stone;case ResourceType.Fiber:return fiber;case ResourceType.Berries:return berries;case ResourceType.Water:return water;case ResourceType.Iron:return iron;case ResourceType.Crystal:return crystal;default:return 0;}}
  public int Count(CraftedItem item){switch(item){case CraftedItem.Axe:return axes;case CraftedItem.Pickaxe:return pickaxes;case CraftedItem.Campfire:return campfires;case CraftedItem.IronAxe:return ironAxes;case CraftedItem.IronPickaxe:return ironPickaxes;default:return 0;}}
  public void Add(ResourceType type,int amount){amount=Mathf.Max(0,amount);if(amount==0)return;switch(type){case ResourceType.Wood:wood+=amount;break;case ResourceType.Stone:stone+=amount;break;case ResourceType.Fiber:fiber+=amount;break;case ResourceType.Berries:berries+=amount;break;case ResourceType.Water:water+=amount;break;case ResourceType.Iron:iron+=amount;break;case ResourceType.Crystal:crystal+=amount;break;}Changed?.Invoke();}
  public bool Spend(ResourceType type,int amount){amount=Mathf.Max(0,amount);if(Count(type)<amount)return false;switch(type){case ResourceType.Wood:wood-=amount;break;case ResourceType.Stone:stone-=amount;break;case ResourceType.Fiber:fiber-=amount;break;case ResourceType.Berries:berries-=amount;break;case ResourceType.Water:water-=amount;break;case ResourceType.Iron:iron-=amount;break;case ResourceType.Crystal:crystal-=amount;break;}Changed?.Invoke();return true;}
  public void AddCrafted(CraftedItem item,int amount=1){amount=Mathf.Max(0,amount);switch(item){case CraftedItem.Axe:axes+=amount;break;case CraftedItem.Pickaxe:pickaxes+=amount;break;case CraftedItem.Campfire:campfires+=amount;break;case CraftedItem.IronAxe:ironAxes+=amount;break;case CraftedItem.IronPickaxe:ironPickaxes+=amount;break;}Changed?.Invoke();}
  public void SetCounts(int newWood,int newStone,int newFiber,int newAxes=0,int newPickaxes=0,int newCampfires=0,int newBerries=0,int newWater=0,int newIron=0,int newCrystal=0,int newIronAxes=0,int newIronPickaxes=0){wood=Mathf.Max(0,newWood);stone=Mathf.Max(0,newStone);fiber=Mathf.Max(0,newFiber);axes=Mathf.Max(0,newAxes);pickaxes=Mathf.Max(0,newPickaxes);campfires=Mathf.Max(0,newCampfires);berries=Mathf.Max(0,newBerries);water=Mathf.Max(0,newWater);iron=Mathf.Max(0,newIron);crystal=Mathf.Max(0,newCrystal);ironAxes=Mathf.Max(0,newIronAxes);ironPickaxes=Mathf.Max(0,newIronPickaxes);Changed?.Invoke();}
 }
}