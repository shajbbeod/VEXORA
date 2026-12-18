using UnityEngine;

namespace AikoSurvival {
 public sealed class SurvivalProgression : MonoBehaviour {
  private const string LevelKey="Aiko_Progress_Level";
  private const string XPKey="Aiko_Progress_XP";
  [SerializeField] private int maxLevel=50;
  private int level=1;
  private int xp;
  private string notice="";
  private float noticeUntil;

  public int Level=>level;
  public int CurrentXP=>xp;
  public int XPToNext=>level>=maxLevel?0:XPRequired(level);

  private void Awake(){
   level=Mathf.Clamp(PlayerPrefs.GetInt(LevelKey,1),1,maxLevel);
   xp=Mathf.Max(0,PlayerPrefs.GetInt(XPKey,0));
   if(level>=maxLevel)xp=0;
   else xp=Mathf.Clamp(xp,0,XPRequired(level)-1);
  }

  public void AwardGatherXP(int amount){
   if(amount>0)AwardXP(Mathf.Clamp(amount*2,2,30),"Recolección");
  }
  public void AwardCraftXP(){AwardXP(30,"Fabricación");}
  public void AwardEnemyXP(bool boss){AwardXP(boss?130:45,boss?"Jefe derrotado":"Enemigo derrotado");}

  public void AwardXP(int amount,string reason){
   if(amount<=0||level>=maxLevel)return;
   xp+=amount;
   int gained=0;
   while(level<maxLevel&&xp>=XPRequired(level)){
    xp-=XPRequired(level);
    level++;
    gained++;
    GrantLevelReward();
   }
   if(level>=maxLevel)xp=0;
   Save();
   notice=gained>0?reason+"  •  ¡Nivel "+level+"! Recompensas obtenidas.":"+"+amount+" EXP  •  "+reason;
   noticeUntil=Time.time+3.5f;
  }

  private int XPRequired(int currentLevel){return 100+(currentLevel-1)*50;}

  private void GrantLevelReward(){
   var inventory=GetComponent<Inventory>();
   if(inventory!=null){
    inventory.Add(ResourceType.Wood,3);
    inventory.Add(ResourceType.Stone,2);
    if(level%5==0)inventory.Add(ResourceType.Crystal,1);
   }
   var vitals=GetComponent<SurvivalVitals>();
   if(vitals!=null)vitals.Restore(10f);
  }

  private void Save(){
   PlayerPrefs.SetInt(LevelKey,level);
   PlayerPrefs.SetInt(XPKey,xp);
   PlayerPrefs.Save();
  }

  private void OnGUI(){
   GUI.depth=2;
   float width=Mathf.Min(220f,Screen.width*.55f);
   float x=Screen.width-width-12f;
   float y=12f;
   GUI.Box(new Rect(x,y,width,55f),"");
   GUI.Label(new Rect(x+8f,y+5f,width-16f,18f),"NIVEL "+level+"  •  "+(level>=maxLevel?"MÁXIMO":xp+"/"+XPRequired(level)+" EXP"));
   if(level<maxLevel){
    float ratio=Mathf.Clamp01((float)xp/XPRequired(level));
    GUI.Box(new Rect(x+8f,y+29f,width-16f,12f),"");
    GUI.Box(new Rect(x+9f,y+30f,(width-18f)*ratio,10f),"");
   }
   if(Time.time<noticeUntil)GUI.Box(new Rect(x-30f,y+61f,width+30f,34f),notice);
  }
 }
}