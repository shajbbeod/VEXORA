extends Node3D

const PLAYER_SCRIPT = preload("res://Scripts/Player.gd")
const ENEMY_SCRIPT = preload("res://Scripts/Enemy.gd")
const JOYSTICK_SCRIPT = preload("res://Scripts/VirtualJoystick.gd")
var player_ref: CharacterBody3D
var status_label: Label
var wood := 0
var berries := 0
var stone_count := 0
var water := 0

func _ready() -> void:
	_build_environment()
	_build_player()
	_build_resources()
	_build_enemy()
	_build_hud()

func _build_environment() -> void:
	var ground := StaticBody3D.new()
	ground.name = "Ground"
	add_child(ground)
	var mesh := MeshInstance3D.new()
	var plane := BoxMesh.new()
	plane.size = Vector3(100, 1, 100)
	mesh.mesh = plane
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.16, 0.29, 0.20)
	mesh.material_override = mat
	ground.add_child(mesh)
	var shape := CollisionShape3D.new()
	var box := BoxShape3D.new()
	box.size = plane.size
	shape.shape = box
	ground.add_child(shape)
	for i in range(28):
		var tree := StaticBody3D.new()
		tree.position = Vector3(randf_range(-42,42), 0, randf_range(-42,42))
		if Vector2(tree.position.x,tree.position.z).length() < 9:
			 tree.position.x += 14
		add_child(tree)
		var trunk := MeshInstance3D.new()
		var trunk_mesh := CylinderMesh.new()
		trunk_mesh.top_radius = 0.28
		trunk_mesh.bottom_radius = 0.42
		trunk_mesh.height = 2.2
		trunk.mesh = trunk_mesh
		trunk.position.y = 1.1
		var bark := StandardMaterial3D.new()
		bark.albedo_color = Color(0.28,0.16,0.09)
		trunk.material_override = bark
		tree.add_child(trunk)
		var crown := MeshInstance3D.new()
		var crown_mesh := SphereMesh.new()
		crown_mesh.radius = 1.25
		crown_mesh.height = 2.5
		crown.mesh = crown_mesh
		crown.position.y = 2.8
		var leaves := StandardMaterial3D.new()
		leaves.albedo_color = Color(0.08,0.31,0.17)
		crown.material_override = leaves
		tree.add_child(crown)
		var col := CollisionShape3D.new()
		var colshape := CylinderShape3D.new()
		colshape.height = 3.2
		colshape.radius = 0.55
		col.shape = colshape
		col.position.y = 1.6
		tree.add_child(col)
	for i in range(8):
		var rock := MeshInstance3D.new()
		var sphere := SphereMesh.new()
		sphere.radius = randf_range(0.7,1.6)
		sphere.height = sphere.radius * 1.4
		rock.mesh = sphere
		rock.position = Vector3(randf_range(-35,35),0.5,randf_range(-35,35))
		var stone := StandardMaterial3D.new()
		stone.albedo_color = Color(0.30,0.32,0.36)
		rock.material_override = stone
		add_child(rock)

func _build_player() -> void:
	var player := CharacterBody3D.new()
	player.name = "Aiko"
	player.set_script(PLAYER_SCRIPT)
	player.position = Vector3(0,1,0)
	player_ref = player
	add_child(player)
	player_ref.survival_changed.connect(_update_status)

func _build_resources() -> void:
	for i in range(9):
		_create_pickup(Vector3(randf_range(-28,28),0.55,randf_range(-28,28)), "wood")
	for i in range(6):
		_create_pickup(Vector3(randf_range(-30,30),0.55,randf_range(-30,30)), "berry")
	for i in range(8):
		_create_pickup(Vector3(randf_range(-32,32),0.55,randf_range(-32,32)), "stone")
	for i in range(4):
		_create_pickup(Vector3(randf_range(-25,25),0.55,randf_range(-25,25)), "water")

func _create_pickup(pos: Vector3, kind: String) -> void:
	var pickup := Area3D.new()
	pickup.position = pos
	pickup.set_meta("kind",kind)
	var visual := MeshInstance3D.new()
	var orb := SphereMesh.new()
	orb.radius = 0.35
	orb.height = 0.7
	visual.mesh = orb
	var mat := StandardMaterial3D.new()
	mat.albedo_color = Color(0.58,0.31,0.12) if kind == "wood" else (Color(0.9,0.12,0.28) if kind == "berry" else (Color(0.35,0.38,0.43) if kind == "stone" else Color(0.15,0.65,0.95)))
	mat.emission_enabled = true
	mat.emission = mat.albedo_color * 0.22
	visual.material_override = mat
	pickup.add_child(visual)
	var collision := CollisionShape3D.new()
	var sphere := SphereShape3D.new()
	sphere.radius = 1.25
	collision.shape = sphere
	pickup.add_child(collision)
	pickup.body_entered.connect(_on_pickup.bind(pickup))
	add_child(pickup)

func _on_pickup(body: Node3D, pickup: Area3D) -> void:
	if body != player_ref:
		return
	var kind: String = pickup.get_meta("kind")
	match kind:
		"wood": wood += 1
		"berry": berries += 1
		"stone": stone_count += 1
		"water": water += 1
	pickup.queue_free()
	_update_status()

func _build_enemy() -> void:
	var enemy := CharacterBody3D.new()
	enemy.name = "Sombra"
	enemy.set_script(ENEMY_SCRIPT)
	enemy.position = Vector3(12,1,-12)
	enemy.target = player_ref
	add_child(enemy)

func _build_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var joystick := Control.new()
	joystick.set_script(JOYSTICK_SCRIPT)
	joystick.position = Vector2(28,510)
	joystick.size = Vector2(150,150)
	joystick.vector_changed.connect(player_ref.set_virtual_move)
	layer.add_child(joystick)

	var title := Label.new()
	title.text = "AIKO 3D  |  SUPERVIVENCIA"
	title.position = Vector2(24,18)
	title.add_theme_font_size_override("font_size",24)
	layer.add_child(title)
	status_label = Label.new()
	status_label.position = Vector2(24,58)
	status_label.add_theme_font_size_override("font_size",18)
	layer.add_child(status_label)
	_update_status()

	var attack_button := Button.new()
	attack_button.text = "ATACAR"
	attack_button.position = Vector2(1080,555)
	attack_button.size = Vector2(150,90)
	attack_button.add_theme_font_size_override("font_size",22)
	attack_button.pressed.connect(player_ref.attack)
	layer.add_child(attack_button)

	var jump_button := Button.new()
	jump_button.text = "SALTAR"
	jump_button.position = Vector2(1080,455)
	jump_button.size = Vector2(150,75)
	jump_button.add_theme_font_size_override("font_size",20)
	jump_button.pressed.connect(_jump_player)
	layer.add_child(jump_button)

	var eat_button := Button.new()
	eat_button.text = "COMER"
	eat_button.position = Vector2(900,555)
	eat_button.size = Vector2(150,75)
	eat_button.pressed.connect(_eat_berry)
	layer.add_child(eat_button)

	var drink_button := Button.new()
	drink_button.text = "BEBER"
	drink_button.position = Vector2(900,465)
	drink_button.size = Vector2(150,75)
	drink_button.pressed.connect(_drink_water)
	layer.add_child(drink_button)

	var craft_button := Button.new()
	craft_button.text = "CREAR REFUGIO"
	craft_button.position = Vector2(690,555)
	craft_button.size = Vector2(190,75)
	craft_button.pressed.connect(_craft_shelter)
	layer.add_child(craft_button)

func _eat_berry() -> void:
	if berries > 0:
		berries -= 1
		player_ref.eat_berry()
		_update_status()

func _drink_water() -> void:
	if water > 0:
		water -= 1
		player_ref.drink_water()
		_update_status()

func _craft_shelter() -> void:
	if wood < 4 or stone_count < 3:
		status_label.text = "Necesitas 4 madera y 3 piedra para el refugio."
		return
	wood -= 4
	stone_count -= 3
	var origin := player_ref.global_position + (-player_ref.global_transform.basis.z * 4.0)
	_create_shelter(origin)
	_update_status()

func _create_shelter(origin: Vector3) -> void:
	var shelter := Node3D.new()
	shelter.name = "RefugioConstruido"
	shelter.position = origin
	add_child(shelter)
	_add_shelter_piece(shelter, Vector3(0,0.15,0), Vector3(5,0.3,5), Color(0.36,0.23,0.13))
	_add_shelter_piece(shelter, Vector3(0,1.4,-2.35), Vector3(5,2.5,0.3), Color(0.30,0.19,0.12))
	_add_shelter_piece(shelter, Vector3(-2.35,1.4,0), Vector3(0.3,2.5,5), Color(0.30,0.19,0.12))
	_add_shelter_piece(shelter, Vector3(2.35,1.4,0), Vector3(0.3,2.5,5), Color(0.30,0.19,0.12))
	_add_shelter_piece(shelter, Vector3(0,2.7,0), Vector3(5.2,0.3,5.2), Color(0.20,0.13,0.10))

func _add_shelter_piece(parent: Node3D, pos: Vector3, dimensions: Vector3, tint: Color) -> void:
	var body := StaticBody3D.new()
	body.position = pos
	parent.add_child(body)
	var mesh := MeshInstance3D.new()
	var box := BoxMesh.new()
	box.size = dimensions
	mesh.mesh = box
	var mat := StandardMaterial3D.new()
	mat.albedo_color = tint
	mesh.material_override = mat
	body.add_child(mesh)
	var collision := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = dimensions
	collision.shape = shape
	body.add_child(collision)

func _jump_player() -> void:
	if player_ref.is_on_floor():
		player_ref.velocity.y = 5.0

func _update_status() -> void:
	if status_label:
		status_label.text = "Madera: %d  Piedra: %d  Bayas: %d  Agua: %d\nSalud: %d  Hambre: %d  Sed: %d" % [wood, stone_count, berries, water, int(player_ref.health), int(player_ref.hunger), int(player_ref.thirst)]
