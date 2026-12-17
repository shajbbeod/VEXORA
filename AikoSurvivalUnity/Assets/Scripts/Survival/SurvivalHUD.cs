using UnityEngine;
namespace AikoSurvival {
 public sealed class SurvivalHUD : MonoBehaviour {
  private SurvivalVitals vitals;private Inventory inventory;private GUIStyle titleStyle;
  private Texture2D healthTexture,staminaTexture,hungerTexture,thirstTexture,backgroundTexture;
  private void Start(){vitals=FindObjectOfType<SurvivalVitals>();inventory=FindObjectOfType<Inventory>();healthTexture=MakeTexture(new Color(.78f,.18f,.16f));staminaTexture=MakeTexture(new Color(.2f,.68f,.3f));hungerTexture=MakeTexture(new Color(.9f,.58f,.16f));thirstTexture=MakeTexture(new Color(.18f,.58f,.9f));backgroundTexture=MakeTexture(new Color(0,0,0,.62f));}
  private Texture2D MakeTexture(Color color){var t=new Texture2D(1,1);t.SetPixel(0,0,color);t.Apply();return t;}
  private void EnsureStyles(){if(titleStyle!=null)return;titleStyle=new GUIStyle(GUI.skin.label){fontSize=Mathf.Max(14,Screen.width/58),fontStyle=FontStyle.Bold,normal={textColor=Color.white}};}
  private void DrawBar(float x,float y,float width,float height,float value,Texture2D fill,string label){GUI.DrawTexture(new Rect(x,y,width,height),backgroundTexture);GUI.DrawTexture(new Rect(x+2,y+2,(width-4)*Mathf.Clamp01(value),height-4),fill);GUI.Label(new Rect(x+6,y-2,width-12,height+4),label,titleStyle);}
  private void OnGUI(){if(vitals==null)return;EnsureStyles();float w=Mathf.Clamp(Screen.width*.25f,160,280),h=23,x=18,y=18;DrawBar(x,y,w,h,vitals.Health/100f,healthTexture,"SALUD  "+Mathf.CeilToInt(vitals.Health));DrawBar(x,y+29,w,h,vitals.Stamina/100f,staminaTexture,"RESISTENCIA  "+Mathf.CeilToInt(vitals.Stamina));DrawBar(x,y+58,w,h,vitals.Hunger/vitals.MaxHunger,hungerTexture,"HAMBRE  "+Mathf.CeilToInt(vitals.Hunger));DrawBar(x,y+87,w,h,vitals.Thirst/vitals.MaxThirst,thirstTexture,"SED  "+Mathf.CeilToInt(vitals.Thirst));if(inventory!=null){GUI.Label(new Rect(x,y+118,w,25),"MADERA "+inventory.Count(ResourceType.Wood)+"  PIEDRA "+inventory.Count(ResourceType.Stone),titleStyle);GUI.Label(new Rect(x,y+143,w,25),"FIBRA "+inventory.Count(ResourceType.Fiber),titleStyle);}}
  private void OnDestroy(){if(healthTexture!=null)Destroy(healthTexture);if(staminaTexture!=null)Destroy(staminaTexture);if(hungerTexture!=null)Destroy(hungerTexture);if(thirstTexture!=null)Destroy(thirstTexture);if(backgroundTexture!=null)Destroy(backgroundTexture);}
 }
}