using UnityEngine;
namespace AikoSurvival {
 public sealed class CraftingSystem : MonoBehaviour {
  private Inventory inventory; private WorldSave save; private int selected;
  private readonly CraftedItem[] recipes={CraftedItem.Axe,CraftedItem.Pickaxe,CraftedItem.Campfire,CraftedItem.IronAxe,CraftedItem.IronPickaxe,CraftedItem.Sword,CraftedItem.CrystalBlade};
  public string SelectedName=>Name(recipes[selected]);
  private void Awake(){inventory=GetComponent<Inventory>();save=GetComponent<WorldSave>();}
  public void SelectNext(){selected=(selected+1)%recipes.Length;}
  public bool CraftSelected(){
   if(inventory==null)return false;
   ResourceType[] types={ResourceType.Wood,ResourceType.Stone,ResourceType.Fiber,ResourceType.Iron,ResourceType.Crystal};
   int[] costs=Costs(recipes[selected]);
   for(int i=0;i<types.Length;i++)if(inventory.Count(types[i])<costs[i])return false;
   for(int i=0;i<types.Length;i++)if(costs[i]>0&&!inventory.Spend(types[i],costs[i]))return false;
   inventory.AddCrafted(recipes[selected]);
   var quests=GetComponent<SurvivalQuestTracker>();if(quests!=null)quests.RegisterCraft();
   var progression=GetComponent<SurvivalProgression>();if(progression!=null)progression.AwardCraftXP();
   if(save!=null)save.Save();return true;
  }
  public string RecipeDescription(CraftedItem item){int[] c=Costs(item);return Name(item)+" — Madera "+c[0]+", piedra "+c[1]+", fibra "+c[2]+", hierro "+c[3]+", cristal "+c[4];}
  private int[] Costs(CraftedItem item){switch(item){
   case CraftedItem.Axe:return new[]{3,2,1,0,0};
   case CraftedItem.Pickaxe:return new[]{2,3,1,0,0};
   case CraftedItem.IronAxe:return new[]{2,1,0,3,0};
   case CraftedItem.IronPickaxe:return new[]{2,1,0,3,1};
   case CraftedItem.Sword:return new[]{4,2,1,0,0};
   case CraftedItem.CrystalBlade:return new[]{0,0,0,3,3};
   default:return new[]{4,2,2,0,0};
  }}
  private string Name(CraftedItem item){switch(item){
   case CraftedItem.Axe:return "HACHA";
   case CraftedItem.Pickaxe:return "PICO";
   case CraftedItem.IronAxe:return "HACHA DE HIERRO";
   case CraftedItem.IronPickaxe:return "PICO DE HIERRO";
   case CraftedItem.Sword:return "ESPADA";
   case CraftedItem.CrystalBlade:return "ESPADA DE CRISTAL";
   default:return "FOGATA";
  }}
 }
}