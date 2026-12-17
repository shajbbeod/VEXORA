using UnityEngine;

namespace AikoSurvival {
 public sealed class DayNightCycle : MonoBehaviour {
  [SerializeField] private Light sun;
  [SerializeField, Min(60f)] private float fullDaySeconds=720f;
  [SerializeField] private float startTime01=.28f;
  private float time01;
  public int DayNumber { get; private set; } = 1;
  public bool IsNight=>time01<.22f||time01>.76f;

  private void Awake(){time01=Mathf.Repeat(startTime01,1f);}
  public void SetSun(Light value){sun=value;}
  private void Update(){
   float previousTime=time01;
   time01=Mathf.Repeat(time01+Time.deltaTime/Mathf.Max(60f,fullDaySeconds),1f);
   if(time01<previousTime)DayNumber++;
   float angle=time01*360f-90f;
   if(sun!=null){
    sun.transform.rotation=Quaternion.Euler(angle,35f,0f);
    float daylight=Mathf.Clamp01(Mathf.Sin(time01*Mathf.PI*2f)*1.15f+.12f);
    sun.intensity=Mathf.Lerp(.08f,1.15f,daylight);
    sun.color=Color.Lerp(new Color(.34f,.43f,.72f),new Color(1f,.91f,.76f),daylight);
   }
   float daylightLevel=Mathf.Clamp01(Mathf.Sin(time01*Mathf.PI*2f)*1.1f+.18f);
   RenderSettings.ambientLight=Color.Lerp(new Color(.055f,.07f,.14f),new Color(.55f,.58f,.52f),daylightLevel);
   RenderSettings.fog=true;
   RenderSettings.fogColor=Color.Lerp(new Color(.075f,.09f,.17f),new Color(.62f,.72f,.68f),daylightLevel);
   RenderSettings.fogMode=FogMode.Exponential;
   RenderSettings.fogDensity=Mathf.Lerp(.012f,.004f,daylightLevel);
  }
 }
}