extends CharacterBody3D

signal defeated(enemy_type: String)

var enemy_type := "stalker"
var health := 90.0
var attack_damage := 8.0
var attack_interval := 1.5
var target: Node3D
var attack_timer := 0.0
var move_speed := 2.8

func _ready() -> void:
	add_to_group("enemies")
	match enemy_type:
		"runner":
			health = 55.0
			move_speed = 4.2
			attack_damage = 5.0
			attack_interval = 1.0
		"brute":
			health = 180.0
			move_speed = 1.9
			attack_damage = 15.0
			attack_interval = 2.0
		"boss":
			health = 450.0
			move_speed = 2.3
			attack_damage = 12.0
			attack_interval = 1.4
		_:
			health = 90.0
			move_speed = 2.8
			attack_damage = 8.0
			attack_interval = 1.5
	var visual := MeshInstance3D.new()
	var mesh := CapsuleMesh.new()
	mesh.radius = 0.58
	mesh.height = 1.9
	visual.mesh = mesh
	visual.position.y = 0.95
	if enemy_type == "boss":
		visual.scale = Vector3(2.0, 2.0, 2.0)
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.78,0.25,0.18) if enemy_type == "runner" else (Color(0.22,0.20,0.24) if enemy_type == "brute" else (Color(0.72,0.08,0.16) if enemy_type == "boss" else Color(0.28,0.12,0.42)))
	visual.material_override = mat
	add_child(visual)
	var shape := CollisionShape3D.new()
	var capsule := CapsuleShape3D.new()
	capsule.radius = 0.48
	capsule.height = 1.9
	shape.shape = capsule
	shape.position.y = 0.95
	add_child(shape)

func _physics_process(delta: float) -> void:
	if target == null or not is_instance_valid(target):
		return
	var offset := target.global_position - global_position
	offset.y = 0
	if offset.length() > 1.8:
		var direction := offset.normalized()
		velocity.x = direction.x * move_speed
		velocity.z = direction.z * move_speed
		rotation.y = atan2(-direction.x,-direction.z)
	else:
		velocity.x = 0
		velocity.z = 0
		attack_timer -= delta
		if attack_timer <= 0:
			attack_timer = attack_interval
			if target.has_method("take_damage"):
				target.take_damage(attack_damage)
	if not is_on_floor():
		velocity.y -= 9.8 * delta
	move_and_slide()

func take_damage(amount: float) -> void:
	health -= amount
	if health <= 0:
		defeated.emit(enemy_type)
		queue_free()
