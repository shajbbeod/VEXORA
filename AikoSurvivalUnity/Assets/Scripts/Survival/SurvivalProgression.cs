using UnityEngine;

namespace AikoSurvival {
 public sealed class SurvivalProgression : MonoBehaviour {
  private const string LevelKey="Aiko_Progress_Level",XPKey="Aiko_Progress_XP",PointsKey="Aiko_Skill_Points";
  private const string CombatKey="Aiko_Skill_Combat",ForageKey="Aiko_Skill_Foraging",EnduranceKey="Aiko_Skill_Endurance";
  [SerializeField] private int maxLevel=50;
  private int level=1,xp,skillPoints,combatRank,foragingRank,enduranceRank;
  private string notice="";
  private float noticeUntil;
  private bool showSkills;

  public int Level=>level;
  public int CurrentXP=>xp;
  public int XPToNext=>level>=maxLevel?0:XPRequired(level);
  public int SkillPoints=>skillPoints;
  public int CombatRank=>combatRank;
  public int ForagingRank=>foragingRank;
  public int EnduranceRank=>enduranceRank;
  public float DamageMultiplier=>1f+combatRank*.08f;
  public int ForagingBonus=>foragingRank/2;
  public float EnduranceBonus=>enduranceRank*10f;

  private void Awake(){
   level=Mathf.Clamp(PlayerPrefs.GetInt(LevelKey,1),1,maxLevel);
   xp=Mathf.Max(0,PlayerPrefs.GetInt(XPKey,0));
   skillPoints=Mathf.Max(0,PlayerPrefs.GetInt(PointsKey,Mathf.Max(0,level-1)));
   combatRank=Mathf.Clamp(PlayerPrefs.GetInt(CombatKey,0),0,5);
   foragingRank=Mathf.Clamp(PlayerPrefs.GetInt(ForageKey,0),0,5);
   enduranceRank=Mathf.Clamp(PlayerPrefs.GetInt(EnduranceKey,0),0,5);
   skillPoints=Mathf.Max(0,skillPoints-combatRank-foragingRank-enduranceRank);
   if(level>=maxLevel)xp=0;
   else xp=Mathf.Clamp(xp,0,XPRequired(level)-1);
  }

  public void AwardGatherXP(int amount){if(amount>0)AwardXP(Mathf.Clamp(amount*2,2,30),"Recolección");}
  public void AwardCraftXP(){AwardXP(30,"Fabricación");}
  public void AwardEnemyXP(bool boss){AwardXP(boss?130:45,boss?"Jefe derrotado":"Enemigo derrotado");}

  public void AwardXP(int amount,string reason){
   if(amount<=0||level>=maxLevel)return;
   xp+=amount;int gained=0;
   while(level<maxLevel&&xp>=XPRequired(level)){
    xp-=XPRequired(level);level++;gained++;skillPoints++;GrantLevelReward();
   }
   if(level>=maxLevel)xp=0;
   Save();
   notice=gained>0?reason+" • Nivel "+level+" y +"+gained+" punto(s) de habilidad":"+"+amount+" EXP • "+reason;
   noticeUntil=Time.time+3.5f;
  }

  public bool UnlockCombat(){if(!CanSpend(combatRank))return false;combatRank++;SpendPoint();return true;}
  public bool UnlockForaging(){if(!CanSpend(foragingRank))return false;foragingRank++;SpendPoint();return true;}
  public bool UnlockEndurance(){if(!CanSpend(enduranceRank))return false;enduranceRank++;SpendPoint();return true;}
  private bool CanSpend(int rank){return skillPoints>0&&rank<5;}
  private void SpendPoint(){skillPoints--;Save();notice="Habilidad mejorada";noticeUntil=Time.time+2.5f;}
  private int XPRequired(int currentLevel){return 100+(currentLevel-1)*50;}

  private void GrantLevelReward(){
   var inventory=GetComponent<Inventory>();
   if(inventory!=null){inventory.Add(ResourceType.Wood,3);inventory.Add(ResourceType.Stone,2);if(level%5==0)inventory.Add(ResourceType.Crystal,1);}
   var vitals=GetComponent<SurvivalVitals>();if(vitals!=null)vitals.Restore(10f);
  }

  private void Save(){
   PlayerPrefs.SetInt(LevelKey,level);PlayerPrefs.SetInt(XPKey,xp);PlayerPrefs.SetInt(PointsKey,skillPoints);
   PlayerPrefs.SetInt(CombatKey,combatRank);PlayerPrefs.SetInt(ForageKey,foragingRank);PlayerPrefs.SetInt(EnduranceKey,enduranceRank);
   PlayerPrefs.Save();
  }

  private void OnGUI(){
   GUI.depth=2;
   float width=Mathf.Min(220f,Screen.width*.55f),x=Screen.width-width-12f,y=12f;
   GUI.Box(new Rect(x,y,width,55f),"");
   GUI.Label(new Rect(x+8f,y+5f,width-16f,18f),"NIVEL "+level+" • "+(level>=maxLevel?"MÁXIMO":xp+"/"+XPRequired(level)+" EXP"));
   if(level<maxLevel){float ratio=Mathf.Clamp01((float)xp/XPRequired(level));GUI.Box(new Rect(x+8f,y+29f,width-16f,12f),"");GUI.Box(new Rect(x+9f,y+30f,(width-18f)*ratio,10f),"");}
   if(Time.time<noticeUntil)GUI.Box(new Rect(x-30f,y+61f,width+30f,34f),notice);
   float panelY=Screen.height-156f;
   if(GUI.Button(new Rect(12f,panelY,150f,34f),"HABILIDADES ("+skillPoints+")"))showSkills=!showSkills;
   if(showSkills){
    float panelWidth=Mathf.Min(300f,Screen.width-24f);
    GUI.Box(new Rect(12f,panelY-142f,panelWidth,136f),"ÁRBOL DE HABILIDADES");
    GUI.Label(new Rect(22f,panelY-137f,panelWidth-20f,20f),"Puntos disponibles: "+skillPoints);
    if(GUI.Button(new Rect(22f,panelY-112f,panelWidth-20f,29f),"Combate "+combatRank+"/5  (+8% daño)"))UnlockCombat();
    if(GUI.Button(new Rect(22f,panelY-80f,panelWidth-20f,29f),"Recolección "+foragingRank+"/5  (+1 recurso cada 2)"))UnlockForaging();
    if(GUI.Button(new Rect(22f,panelY-48f,panelWidth-20f,29f),"Resistencia "+enduranceRank+"/5  (+10 energía)"))UnlockEndurance();
   }
  }
 }
}