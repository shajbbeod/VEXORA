using UnityEngine;
using UnityEngine.EventSystems;
namespace AikoSurvival {
 public sealed class MobileActionButton : MonoBehaviour, IPointerDownHandler, IPointerUpHandler {
  public enum Action { Run, Jump, Dodge, Attack, Weapon, Gather, Build, NextPiece, RotateBuild, Demolish, Inventory, NextRecipe, Craft, Eat, Drink }
  [SerializeField] private Action action;
  private ThirdPersonController player; private PlayerInteractor interactor; private BuildSystem builder; private PlayerCombat combat;
  private void Awake(){player=FindObjectOfType<ThirdPersonController>();interactor=FindObjectOfType<PlayerInteractor>();builder=FindObjectOfType<BuildSystem>();combat=FindObjectOfType<PlayerCombat>();}
  public void Configure(Action value){action=value;}
  public void OnPointerDown(PointerEventData e){
   if(action==Action.Run&&player!=null)player.RunHeld=true;
   if(action==Action.Jump&&player!=null)player.QueueJump();
   if(action==Action.Dodge&&player!=null)player.TryDodge();
   if(action==Action.Attack&&combat!=null)combat.Attack();
   if(action==Action.Weapon&&combat!=null)combat.SelectNextWeapon();
   if(action==Action.Gather&&interactor!=null)interactor.Gather();
   if(action==Action.Build&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();else builder.PlaceWoodWall();}
   if(action==Action.NextPiece&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();builder.SelectNextPiece();}
   if(action==Action.RotateBuild&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();builder.RotatePiece();}
   if(action==Action.Demolish&&builder!=null)builder.DemolishTarget();
   if(action==Action.Inventory){var panel=FindObjectOfType<InventoryPanelUI>();if(panel!=null)panel.Toggle();}
   if(action==Action.NextRecipe){var crafting=FindObjectOfType<CraftingSystem>();if(crafting!=null)crafting.SelectNext();}
   if(action==Action.Craft){var crafting=FindObjectOfType<CraftingSystem>();if(crafting!=null)crafting.CraftSelected();}
   if(action==Action.Eat&&interactor!=null)interactor.EatBerries();
   if(action==Action.Drink&&interactor!=null)interactor.DrinkWater();
  }
  public void OnPointerUp(PointerEventData e){if(action==Action.Run&&player!=null)player.RunHeld=false;}
 }
}