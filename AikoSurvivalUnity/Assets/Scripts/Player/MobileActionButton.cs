using UnityEngine;
using UnityEngine.EventSystems;
namespace AikoSurvival {
 public sealed class MobileActionButton : MonoBehaviour, IPointerDownHandler, IPointerUpHandler {
  public enum Action { Run, Jump, Gather, Build, NextPiece, RotateBuild, Demolish, Inventory, NextRecipe, Craft }
  [SerializeField] private Action action;
  private ThirdPersonController player; private PlayerInteractor interactor; private BuildSystem builder;
  private void Awake(){player=FindObjectOfType<ThirdPersonController>();interactor=FindObjectOfType<PlayerInteractor>();builder=FindObjectOfType<BuildSystem>();}
  public void Configure(Action value){action=value;}
  public void OnPointerDown(PointerEventData e){
   if(action==Action.Run&&player!=null)player.RunHeld=true;
   if(action==Action.Jump&&player!=null)player.QueueJump();
   if(action==Action.Gather&&interactor!=null)interactor.Gather();
   if(action==Action.Build&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();else builder.PlaceWoodWall();}
   if(action==Action.NextPiece&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();builder.SelectNextPiece();}
   if(action==Action.RotateBuild&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();builder.RotatePiece();}
   if(action==Action.Demolish&&builder!=null)builder.DemolishTarget();
   if(action==Action.Inventory){var panel=FindObjectOfType<InventoryPanelUI>();if(panel!=null)panel.Toggle();}\n   if(action==Action.NextRecipe){var crafting=FindObjectOfType<CraftingSystem>();if(crafting!=null)crafting.SelectNext();}\n   if(action==Action.Craft){var crafting=FindObjectOfType<CraftingSystem>();if(crafting!=null)crafting.CraftSelected();}
  }
  public void OnPointerUp(PointerEventData e){if(action==Action.Run&&player!=null)player.RunHeld=false;}
 }
}