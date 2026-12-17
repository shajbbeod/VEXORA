using UnityEngine;
namespace AikoSurvival {
 public sealed class PlayerCombat : MonoBehaviour {
  [SerializeField] private float attackRange=3.1f,attackCooldown=.55f,attackAngle=105f;
  private float nextAttack; private Inventory inventory; private int selectedWeapon;
  private GameObject weaponVisual; private TextMesh weaponLabel;
  private enum Weapon { Fists, Sword, CrystalBlade }
  private Weapon CurrentWeapon=Weapon.Fists;
  private void Awake(){inventory=GetComponent<Inventory>();CreateWeaponVisual();}
  private void Start(){RefreshWeapon();}
  public void SelectNextWeapon(){
   for(int i=0;i<3;i++){
    selectedWeapon=(selectedWeapon+1)%3;
    if(selectedWeapon==0||(selectedWeapon==1&&inventory!=null&&inventory.Count(CraftedItem.Sword)>0)||(selectedWeapon==2&&inventory!=null&&inventory.Count(CraftedItem.CrystalBlade)>0))break;
   }
   CurrentWeapon=(Weapon)selectedWeapon;RefreshWeapon();
  }
  private void RefreshWeapon(){
   if(weaponVisual!=null)weaponVisual.SetActive(CurrentWeapon!=Weapon.Fists);
   if(weaponLabel!=null)weaponLabel.text=CurrentWeapon==Weapon.Fists?"MANOS":CurrentWeapon==Weapon.Sword?"ESPADA":"CRISTAL";
  }
  private void CreateWeaponVisual(){
   weaponVisual=GameObject.CreatePrimitive(PrimitiveType.Cube);weaponVisual.name="Arma equipada - visual provisional";
   weaponVisual.transform.SetParent(transform,false);weaponVisual.transform.localPosition=new Vector3(.42f,.72f,.48f);
   weaponVisual.transform.localRotation=Quaternion.Euler(12f,0f,-28f);weaponVisual.transform.localScale=new Vector3(.12f,.85f,.16f);
   var renderer=weaponVisual.GetComponent<Renderer>();var mat=new Material(Shader.Find("Universal Render Pipeline/Lit"));mat.color=new Color(.72f,.78f,.86f);renderer.material=mat;
   Destroy(weaponVisual.GetComponent<Collider>());
   var guard=GameObject.CreatePrimitive(PrimitiveType.Cube);guard.name="Empuñadura";guard.transform.SetParent(weaponVisual.transform,false);guard.transform.localPosition=new Vector3(0f,-.36f,0f);guard.transform.localScale=new Vector3(2.8f,.12f,1.4f);
   var guardMat=new Material(Shader.Find("Universal Render Pipeline/Lit"));guardMat.color=new Color(.18f,.12f,.08f);guard.GetComponent<Renderer>().material=guardMat;Destroy(guard.GetComponent<Collider>());
   weaponLabel=gameObject.AddComponent<TextMesh>();weaponLabel.text="MANOS";weaponLabel.characterSize=.08f;weaponLabel.fontSize=36;weaponLabel.anchor=TextAnchor.MiddleCenter;weaponLabel.alignment=TextAlignment.Center;weaponLabel.transform.localPosition=new Vector3(0f,2.2f,0f);
   weaponVisual.SetActive(false);
  }
  public bool Attack(){
   if(Time.time<nextAttack)return false;
   nextAttack=Time.time+attackCooldown;
   float damage=CurrentWeapon==Weapon.CrystalBlade?78f:CurrentWeapon==Weapon.Sword?43f:24f;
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