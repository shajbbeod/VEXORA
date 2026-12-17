using UnityEngine;
using UnityEngine.EventSystems;
namespace AikoSurvival {
 public sealed class MobileActionButton : MonoBehaviour, IPointerDownHandler, IPointerUpHandler {
  public enum Action { Run, Jump, Gather, Build }
  [SerializeField] private Action action;
  private ThirdPersonController player; private PlayerInteractor interactor; private BuildSystem builder;
  private void Awake(){player=FindObjectOfType<ThirdPersonController>();interactor=FindObjectOfType<PlayerInteractor>();builder=FindObjectOfType<BuildSystem>();}
  public void Configure(Action value){action=value;}
  public void OnPointerDown(PointerEventData e){if(action==Action.Run&&player!=null)player.RunHeld=true; if(action==Action.Jump&&player!=null)player.QueueJump(); if(action==Action.Gather&&interactor!=null)interactor.Gather(); if(action==Action.Build&&builder!=null){if(!builder.BuildMode)builder.ToggleBuildMode();else builder.PlaceWoodWall();}}
  public void OnPointerUp(PointerEventData e){if(action==Action.Run&&player!=null)player.RunHeld=false;}
 }
}