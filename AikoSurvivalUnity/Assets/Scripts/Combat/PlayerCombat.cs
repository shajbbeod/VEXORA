using UnityEngine;
namespace AikoSurvival {
 public sealed class PlayerCombat : MonoBehaviour {
  [SerializeField] private float attackRange=3.1f,attackCooldown=.55f,attackAngle=105f;
  private float nextAttack; private Inventory inventory; private SurvivalVitals vitals; private int selectedWeapon;
  private GameObject weaponVisual;
  private enum Weapon { Fists, Sword, CrystalBlade }
  private Weapon currentWeapon=Weapon.Fists;
  private void Awake(){inventory=GetComponent<Inventory>();vitals=GetComponent<SurvivalVitals>();CreateWeaponVisual();}
  public void SelectNextWeapon(){
   if(vitals!=null&&vitals.IsDead)return;
   for(int i=0;i<3;i++){
    selectedWeapon=(selectedWeapon+1)%3;
    if(selectedWeapon==0||(selectedWeapon==1&&inventory!=null&&inventory.Count(CraftedItem.Sword)>0)||(selectedWeapon==2&&inventory!=null&&inventory.Count(CraftedItem.CrystalBlade)>0))break;
   }
   currentWeapon=(Weapon)selectedWeapon;
   if(weaponVisual!=null){weaponVisual.SetActive(currentWeapon!=Weapon.Fists);var r=weaponVisual.GetComponent<Renderer>();if(r!=null)r.material.color=currentWeapon==Weapon.CrystalBlade?new Color(.12f,.85f,1f):new Color(.82f,.84f,.9f);}
  }
  private void CreateWeaponVisual(){
   weaponVisual=GameObject.CreatePrimitive(PrimitiveType.Cube);weaponVisual.name="Arma equipada - visual provisional";
   weaponVisual.transform.SetParent(transform,false);weaponVisual.transform.localPosition=new Vector3(.42f,.72f,.48f);
   weaponVisual.transform.localRotation=Quaternion.Euler(12f,0f,-28f);weaponVisual.transform.localScale=new Vector3(.12f,.85f,.16f);
   var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.72f,.78f,.86f);weaponVisual.GetComponent<Renderer>().material=mat;
   Destroy(weaponVisual.GetComponent<Collider>());
   var guard=GameObject.CreatePrimitive(PrimitiveType.Cube);guard.name="Empuñadura";guard.transform.SetParent(weaponVisual.transform,false);
   guard.transform.localPosition=new Vector3(0f,-.36f,0f);guard.transform.localScale=new Vector3(2.8f,.12f,1.4f);
   var guardMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));guardMat.color=new Color(.18f,.12f,.08f);guard.GetComponent<Renderer>().material=guardMat;Destroy(guard.GetComponent<Collider>());
   weaponVisual.SetActive(false);
  }
  public bool Attack(){
   if(vitals!=null&&vitals.IsDead)return false;
   if(Time.time<nextAttack)return false;
   float staminaCost=currentWeapon==Weapon.CrystalBlade?18f:currentWeapon==Weapon.Sword?12f:8f;
   if(vitals!=null&&!vitals.TrySpendStamina(staminaCost))return false;
   nextAttack=Time.time+attackCooldown;
   float damage=currentWeapon==Weapon.CrystalBlade?78f:currentWeapon==Weapon.Sword?43f:24f;\n   var progression=GetComponent<SurvivalProgression>();if(progression!=null)damage*=progression.DamageMultiplier;
   Vector3 forward=transform.forward;forward.y=0f;
   var enemies=FindObjectsOfType<EnemyHealth>();
   foreach(var enemy in enemies){
    if(enemy==null)continue;
    Vector3 to=enemy.transform.position-transform.position;to.y=0f;
    if(to.magnitude<=attackRange&&Vector3.Angle(forward,to)<=attackAngle*.5f)enemy.TakeDamage(damage);
   }
   return true;
  }
 }
}