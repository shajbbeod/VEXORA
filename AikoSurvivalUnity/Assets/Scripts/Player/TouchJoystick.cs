using UnityEngine;
using UnityEngine.EventSystems;
namespace AikoSurvival {
 public sealed class TouchJoystick : MonoBehaviour, IPointerDownHandler, IPointerUpHandler, IDragHandler {
  [SerializeField] private RectTransform handle; [SerializeField] private float radius=65f;
  private RectTransform rect; private ThirdPersonController player;
  public void SetHandle(RectTransform value){handle=value;}
  private void Awake(){rect=GetComponent<RectTransform>();player=FindObjectOfType<ThirdPersonController>();}
  public void OnPointerDown(PointerEventData e)=>OnDrag(e);
  public void OnDrag(PointerEventData e){if(rect==null||player==null)return;RectTransformUtility.ScreenPointToLocalPointInRectangle(rect,e.position,e.pressEventCamera,out var p);Vector2 v=Vector2.ClampMagnitude(p/radius,1);player.MoveInput=v;if(handle!=null)handle.anchoredPosition=v*radius;}
  public void OnPointerUp(PointerEventData e){if(player!=null)player.MoveInput=Vector2.zero;if(handle!=null)handle.anchoredPosition=Vector2.zero;}
 }
}