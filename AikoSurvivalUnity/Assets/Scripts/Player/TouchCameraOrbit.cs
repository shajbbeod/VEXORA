using UnityEngine;
using UnityEngine.EventSystems;
namespace AikoSurvival {
 public sealed class TouchCameraOrbit : MonoBehaviour, IPointerDownHandler, IPointerUpHandler, IDragHandler {
  [SerializeField] private ThirdPersonCameraFollow cameraFollow;
  [SerializeField] private float sensitivity=.18f;
  private int activePointer=-1;
  private void Awake(){if(cameraFollow==null)cameraFollow=FindObjectOfType<ThirdPersonCameraFollow>();}
  public void OnPointerDown(PointerEventData e){activePointer=e.pointerId;}
  public void OnDrag(PointerEventData e){if(activePointer!=e.pointerId||cameraFollow==null)return;cameraFollow.AddTouchOrbit(e.delta*sensitivity);}
  public void OnPointerUp(PointerEventData e){if(activePointer==e.pointerId)activePointer=-1;}
 }
}