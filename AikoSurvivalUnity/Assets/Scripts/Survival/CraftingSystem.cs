using UnityEngine;
namespace AikoSurvival {
 public sealed class CraftingSystem : MonoBehaviour {
  private Inventory inventory; private WorldSave save; private int selected;
  private readonly CraftedItem[] recipes={CraftedItem.Axe,CraftedItem.Pickaxe,CraftedItem.Campfire};
  public string SelectedName=>Name(recipes[selected]);
  private void Awake(){inventory=GetComponent<Inventory>();save=GetComponent<WorldSave>();}
  public void SelectNext(){selected=(selected+1)%recipes.Length;}
  public bool CraftSelected(){
   if(inventory==null)return false;
   ResourceType[] types={ResourceType.Wood,ResourceType.Stone,ResourceType.Fiber};
   int[] costs=Costs(recipes[selected]);
   for(int i=0;i<types.Length;i++)if(inventory.Count(types[i])<costs[i])return false;
   for(int i=0;i<types.Length;i++)if(costs[i]>0)inventory.Spend(types[i],costs[i]);
   inventory.AddCrafted(recipes[selected]);if(save!=null)save.Save();return true;
  }
  public string RecipeDescription(CraftedItem item){int[] c=Costs(item);return Name(item)+" — Madera "+c[0]+", piedra "+c[1]+", fibra "+c[2];}
  private int[] Costs(CraftedItem item){switch(item){case CraftedItem.Axe:return new[]{3,2,1};case CraftedItem.Pickaxe:return new[]{2,3,1};default:return new[]{4,2,2};}}
  private string Name(CraftedItem item){switch(item){case CraftedItem.Axe:return "HACHA";case CraftedItem.Pickaxe:return "PICO";default:return "FOGATA";}}
 }
}