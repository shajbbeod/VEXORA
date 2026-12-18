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
var medkits := 0
var axes := 0
var pickaxes := 0
var axe_durability := 0
var pickaxe_durability := 0
var build_types := ["CIMIENTO", "PARED", "PUERTA", "VENTANA", "TECHO"]
var build_index := 0
var build_rotation := 0
var built_pieces: Array[Dictionary] = []
var inventory_save_timer := 0.0
var dungeon_root: Node3D
var dungeon_active := false
var dungeon_boss_spawned := false
var dungeon_boss_defeated := false
var dungeon_chest_claimed := false
var relics := 0
var experience := 0
var player_level := 1
var skill_points := 0
var dungeon_guards_spawned := false

func _process(delta: float) -> void:
	inventory_save_timer += delta
	if inventory_save_timer >= 20.0:
		inventory_save_timer = 0.0
		_save_inventory()

func _ready() -> void:
	_build_environment()
	_build_player()
	_load_inventory()
	_build_resources()
	_build_enemy()
	_build_hud()
	_load_buildings()
	_build_dungeon_entrance()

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
		"wood":
			wood += 2 if axe_durability > 0 else 1
			if axe_durability > 0:
				axe_durability -= 1
		"berry": berries += 1
		"stone":
			stone_count += 2 if pickaxe_durability > 0 else 1
			if pickaxe_durability > 0:
				pickaxe_durability -= 1
		"water": water += 1
	pickup.queue_free()
	_save_inventory()
	_update_status()


func _build_dungeon_entrance() -> void:
	var portal := Area3D.new()
	portal.name = "PortalMazmorra"
	portal.position = Vector3(0, 1.0, -18)
	var visual := MeshInstance3D.new()
	var ring := TorusMesh.new()
	ring.inner_radius = 1.1
	ring.outer_radius = 1.45
	visual.mesh = ring
	var glow := StandardMaterial3D.new()
	glow.albedo_color = Color(0.18, 0.55, 0.95)
	glow.emission_enabled = true
	glow.emission = Color(0.08, 0.3, 0.9)
	visual.material_override = glow
	portal.add_child(visual)
	var collision := CollisionShape3D.new()
	var shape := SphereShape3D.new()
	shape.radius = 2.0
	collision.shape = shape
	portal.add_child(collision)
	portal.body_entered.connect(_enter_dungeon)
	add_child(portal)

func _enter_dungeon(body: Node3D) -> void:
	if body != player_ref or dungeon_active:
		return
	dungeon_active = true
	if dungeon_root == null:
		_create_dungeon_room()
	player_ref.global_position = Vector3(0, 1, 30)
	if not dungeon_guards_spawned:
		dungeon_guards_spawned = true
		_spawn_enemy("runner", Vector3(-5, 1, 22), "VigiaNorte")
		_spawn_enemy("stalker", Vector3(5, 1, 29), "VigiaSur")
	if not dungeon_boss_defeated and not dungeon_boss_spawned:
		dungeon_boss_spawned = true
		_spawn_enemy("boss", Vector3(0, 1, 38), "GuardianMazmorra")
	status_label.text = "MAZMORRA: derrota al guardián y reclama el cofre."

func _create_dungeon_room() -> void:
	dungeon_root = Node3D.new()
	dungeon_root.name = "Mazmorra"
	add_child(dungeon_root)
	_add_dungeon_block(Vector3(0, -0.35, 30), Vector3(24, 0.7, 28), Color(0.16, 0.16, 0.2))
	_add_dungeon_block(Vector3(0, 2.0, 16.5), Vector3(24, 4, 1), Color(0.12, 0.12, 0.17))
	_add_dungeon_block(Vector3(-11.5, 2.0, 30), Vector3(1, 4, 28), Color(0.12, 0.12, 0.17))
	_add_dungeon_block(Vector3(11.5, 2.0, 30), Vector3(1, 4, 28), Color(0.12, 0.12, 0.17))
	_add_dungeon_block(Vector3(0, 2.0, 43.5), Vector3(24, 4, 1), Color(0.12, 0.12, 0.17))
	_add_dungeon_block(Vector3(0, 4.2, 30), Vector3(24, 0.4, 28), Color(0.08, 0.08, 0.12))
	_add_dungeon_block(Vector3(-7.5, 2.0, 24), Vector3(9, 3.5, 0.7), Color(0.19, 0.16, 0.24))
	_add_dungeon_block(Vector3(7.5, 2.0, 24), Vector3(9, 3.5, 0.7), Color(0.19, 0.16, 0.24))
	_add_dungeon_block(Vector3(-7.5, 2.0, 34), Vector3(9, 3.5, 0.7), Color(0.19, 0.16, 0.24))
	_add_dungeon_block(Vector3(7.5, 2.0, 34), Vector3(9, 3.5, 0.7), Color(0.19, 0.16, 0.24))
	_add_dungeon_crystal(Vector3(-8.5, 1.2, 20), Color(0.18, 0.55, 0.95))
	_add_dungeon_crystal(Vector3(8.5, 1.2, 28), Color(0.55, 0.25, 0.95))
	_add_dungeon_crystal(Vector3(-8.5, 1.2, 38), Color(0.18, 0.8, 0.65))
	var exit_area := Area3D.new()
	exit_area.position = Vector3(0, 1, 18.5)
	var exit_shape := CollisionShape3D.new()
	var exit_sphere := SphereShape3D.new()
	exit_sphere.radius = 1.8
	exit_shape.shape = exit_sphere
	exit_area.add_child(exit_shape)
	exit_area.body_entered.connect(_exit_dungeon)
	dungeon_root.add_child(exit_area)
	_create_dungeon_chest()


func _add_dungeon_crystal(pos: Vector3, tint: Color) -> void:
	var crystal := MeshInstance3D.new()
	var mesh := PrismMesh.new()
	mesh.size = Vector3(0.65, 2.2, 0.65)
	crystal.mesh = mesh
	crystal.position = pos
	var material := StandardMaterial3D.new()
	material.albedo_color = tint
	material.emission_enabled = true
	material.emission = tint * 0.8
	crystal.material_override = material
	dungeon_root.add_child(crystal)

func _add_dungeon_block(pos: Vector3, dimensions: Vector3, tint: Color) -> void:
	var block := StaticBody3D.new()
	block.position = pos
	dungeon_root.add_child(block)
	var mesh := MeshInstance3D.new()
	var cube := BoxMesh.new()
	cube.size = dimensions
	mesh.mesh = cube
	var material := StandardMaterial3D.new()
	material.albedo_color = tint
	mesh.material_override = material
	block.add_child(mesh)
	var collision := CollisionShape3D.new()
	var box := BoxShape3D.new()
	box.size = dimensions
	collision.shape = box
	block.add_child(collision)

func _create_dungeon_chest() -> void:
	var chest := Area3D.new()
	chest.name = "CofreRecompensa"
	chest.position = Vector3(0, 0.8, 40)
	var mesh := MeshInstance3D.new()
	var box_mesh := BoxMesh.new()
	box_mesh.size = Vector3(1.5, 1.0, 1.0)
	mesh.mesh = box_mesh
	var material := StandardMaterial3D.new()
	material.albedo_color = Color(0.75, 0.48, 0.12)
	mesh.material_override = material
	chest.add_child(mesh)
	var collision := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = Vector3(2.0, 2.0, 2.0)
	collision.shape = shape
	chest.add_child(collision)
	chest.body_entered.connect(_claim_dungeon_chest)
	dungeon_root.add_child(chest)

func _claim_dungeon_chest(body: Node3D) -> void:
	if body != player_ref or dungeon_chest_claimed:
		return
	if not dungeon_boss_defeated:
		status_label.text = "El cofre está sellado. Derrota primero al guardián."
		return
	dungeon_chest_claimed = true
	relics += 1
	var roll := randi_range(1, 100)
	var rarity := "COMÚN"
	if roll <= 55:
		wood += 8
		stone_count += 5
	elif roll <= 85:
		rarity = "RARO"
		medkits += 2
		water += 3
	elif roll <= 97:
		rarity = "ÉPICO"
		medkits += 4
		wood += 12
		stone_count += 12
	else:
		rarity = "LEGENDARIO"
		relics += 2
		medkits += 5
		player_ref.attack_power += 5.0
	status_label.text = "¡COFRE %s! Reliquia y botín obtenidos." % rarity
	_save_inventory()
	_update_status()

func _exit_dungeon(body: Node3D) -> void:
	if body != player_ref:
		return
	dungeon_active = false
	player_ref.global_position = Vector3(0, 1, -14)
	status_label.text = "Has salido de la mazmorra."

func _build_enemy() -> void:
	_spawn_enemy("stalker", Vector3(12,1,-12), "Sombra")
	_spawn_enemy("runner", Vector3(-18,1,-10), "Acechador")
	_spawn_enemy("brute", Vector3(22,1,18), "Coloso")

func _spawn_enemy(kind: String, spawn_position: Vector3, enemy_name: String) -> void:
	var enemy := CharacterBody3D.new()
	enemy.name = enemy_name
	enemy.set_script(ENEMY_SCRIPT)
	enemy.enemy_type = kind
	enemy.position = spawn_position
	enemy.target = player_ref
	enemy.defeated.connect(_on_enemy_defeated)
	add_child(enemy)

func _on_enemy_defeated(kind: String) -> void:
	match kind:
		"runner": wood += 2
		"brute": stone_count += 3
		"boss":
			dungeon_boss_defeated = true
			wood += 8
			stone_count += 8
			medkits += 2
		_: berries += 1
	var xp_reward := 25
	match kind:
		"runner": xp_reward = 20
		"brute": xp_reward = 45
		"boss": xp_reward = 200
	_grant_experience(xp_reward)
	_save_inventory()
	_update_status()

func _grant_experience(amount: int) -> void:
	experience += amount
	var required := player_level * 100
	while experience >= required:
		experience -= required
		player_level += 1
		skill_points += 1
		player_ref.attack_power += 3.0
		player_ref.heal(15.0)
		required = player_level * 100
		status_label.text = "¡NIVEL %d! Ataque mejorado y +1 punto de habilidad." % player_level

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

	var select_build_button := Button.new()
	select_build_button.text = "PIEZA: CIMIENTO"
	select_build_button.position = Vector2(650,350)
	select_build_button.size = Vector2(180,55)
	select_build_button.pressed.connect(_cycle_build_piece.bind(select_build_button))
	layer.add_child(select_build_button)

	var rotate_button := Button.new()
	rotate_button.text = "ROTAR 90°"
	rotate_button.position = Vector2(840,350)
	rotate_button.size = Vector2(140,55)
	rotate_button.pressed.connect(_rotate_build_piece)
	layer.add_child(rotate_button)

	var place_button := Button.new()
	place_button.text = "COLOCAR"
	place_button.position = Vector2(990,350)
	place_button.size = Vector2(120,55)
	place_button.pressed.connect(_place_build_piece)
	layer.add_child(place_button)

	var demolish_button := Button.new()
	demolish_button.text = "DEMOLER"
	demolish_button.position = Vector2(1120,350)
	demolish_button.size = Vector2(130,55)
	demolish_button.pressed.connect(_demolish_nearest)
	layer.add_child(demolish_button)

	var axe_button := Button.new()
	axe_button.text = "FABRICAR HACHA"
	axe_button.position = Vector2(650,420)
	axe_button.size = Vector2(170,55)
	axe_button.pressed.connect(_craft_axe)
	layer.add_child(axe_button)

	var pickaxe_button := Button.new()
	pickaxe_button.text = "FABRICAR PICO"
	pickaxe_button.position = Vector2(830,420)
	pickaxe_button.size = Vector2(160,55)
	pickaxe_button.pressed.connect(_craft_pickaxe)
	layer.add_child(pickaxe_button)

	var medkit_craft_button := Button.new()
	medkit_craft_button.text = "CREAR BOTIQUÍN"
	medkit_craft_button.position = Vector2(650,485)
	medkit_craft_button.size = Vector2(180,55)
	medkit_craft_button.pressed.connect(_craft_medkit)
	layer.add_child(medkit_craft_button)

	var medkit_button := Button.new()
	medkit_button.text = "BOTIQUÍN"
	medkit_button.position = Vector2(1000,420)
	medkit_button.size = Vector2(140,55)
	medkit_button.pressed.connect(_use_medkit)
	layer.add_child(medkit_button)

	var attack_upgrade_button := Button.new()
	attack_upgrade_button.text = "MEJORAR ATAQUE"
	attack_upgrade_button.position = Vector2(440,555)
	attack_upgrade_button.size = Vector2(190,55)
	attack_upgrade_button.pressed.connect(_upgrade_attack)
	layer.add_child(attack_upgrade_button)

	var health_upgrade_button := Button.new()
	health_upgrade_button.text = "MEJORAR SALUD"
	health_upgrade_button.position = Vector2(440,620)
	health_upgrade_button.size = Vector2(190,55)
	health_upgrade_button.pressed.connect(_upgrade_health)
	layer.add_child(health_upgrade_button)

	var craft_button := Button.new()
	craft_button.text = "CREAR REFUGIO"
	craft_button.position = Vector2(690,555)
	craft_button.size = Vector2(190,75)
	craft_button.pressed.connect(_craft_shelter)
	layer.add_child(craft_button)


func _save_inventory() -> void:
	var data := ConfigFile.new()
	data.set_value("inventory", "wood", wood)
	data.set_value("inventory", "stone", stone_count)
	data.set_value("inventory", "berries", berries)
	data.set_value("inventory", "water", water)
	data.set_value("inventory", "medkits", medkits)
	data.set_value("inventory", "axes", axes)
	data.set_value("inventory", "pickaxes", pickaxes)
	data.set_value("inventory", "axe_durability", axe_durability)
	data.set_value("inventory", "pickaxe_durability", pickaxe_durability)
	data.set_value("inventory", "relics", relics)
	data.set_value("progress", "experience", experience)
	data.set_value("progress", "level", player_level)
	data.set_value("progress", "skill_points", skill_points)
	data.set_value("progress", "attack_power", player_ref.attack_power if player_ref else 35.0)
	data.set_value("progress", "max_health", player_ref.max_health if player_ref else 100.0)
	data.set_value("dungeon", "boss_defeated", dungeon_boss_defeated)
	data.set_value("dungeon", "chest_claimed", dungeon_chest_claimed)
	data.set_value("dungeon", "guards_spawned", dungeon_guards_spawned)
	if player_ref:
		data.set_value("player", "position", player_ref.global_position)
	data.save("user://aiko_inventory.cfg")

func _load_inventory() -> void:
	var data := ConfigFile.new()
	if data.load("user://aiko_inventory.cfg") != OK:
		return
	wood = int(data.get_value("inventory", "wood", 0))
	stone_count = int(data.get_value("inventory", "stone", 0))
	berries = int(data.get_value("inventory", "berries", 0))
	water = int(data.get_value("inventory", "water", 0))
	medkits = int(data.get_value("inventory", "medkits", 0))
	axes = int(data.get_value("inventory", "axes", 0))
	pickaxes = int(data.get_value("inventory", "pickaxes", 0))
	axe_durability = int(data.get_value("inventory", "axe_durability", 0))
	pickaxe_durability = int(data.get_value("inventory", "pickaxe_durability", 0))
	relics = int(data.get_value("inventory", "relics", 0))
	experience = int(data.get_value("progress", "experience", 0))
	player_level = int(data.get_value("progress", "level", 1))
	skill_points = int(data.get_value("progress", "skill_points", 0))
	player_ref.attack_power = float(data.get_value("progress", "attack_power", 35.0))
	player_ref.max_health = float(data.get_value("progress", "max_health", 100.0))
	player_ref.health = minf(player_ref.health, player_ref.max_health)
	dungeon_boss_defeated = bool(data.get_value("dungeon", "boss_defeated", false))
	dungeon_chest_claimed = bool(data.get_value("dungeon", "chest_claimed", false))
	dungeon_guards_spawned = bool(data.get_value("dungeon", "guards_spawned", false))
	dungeon_boss_spawned = dungeon_boss_defeated
	var saved_position = data.get_value("player", "position", Vector3.ZERO)
	if saved_position is Vector3:
		player_ref.position = saved_position

func _upgrade_attack() -> void:
	if skill_points <= 0:
		status_label.text = "Necesitas un punto de habilidad para mejorar el ataque."
		return
	skill_points -= 1
	player_ref.attack_power += 5.0
	status_label.text = "Ataque mejorado: %.0f" % player_ref.attack_power
	_save_inventory()
	_update_status()

func _upgrade_health() -> void:
	if skill_points <= 0:
		status_label.text = "Necesitas un punto de habilidad para mejorar la salud."
		return
	skill_points -= 1
	player_ref.max_health += 20.0
	player_ref.heal(20.0)
	status_label.text = "Salud máxima mejorada: %.0f" % player_ref.max_health
	_save_inventory()
	_update_status()

func _craft_axe() -> void:
	if wood < 3 or stone_count < 2:
		status_label.text = "Hacha: necesitas 3 madera y 2 piedra."
		return
	wood -= 3
	stone_count -= 2
	axes += 1
	axe_durability += 20
	_save_inventory()
	_update_status()

func _craft_pickaxe() -> void:
	if wood < 2 or stone_count < 3:
		status_label.text = "Pico: necesitas 2 madera y 3 piedra."
		return
	wood -= 2
	stone_count -= 3
	pickaxes += 1
	pickaxe_durability += 20
	_save_inventory()
	_update_status()

func _craft_medkit() -> void:
	if berries < 2 or water < 1:
		status_label.text = "Botiquín: necesitas 2 bayas y 1 agua."
		return
	berries -= 2
	water -= 1
	medkits += 1
	_save_inventory()
	_update_status()

func _use_medkit() -> void:
	if medkits <= 0:
		status_label.text = "No tienes botiquines."
		return
	if player_ref.health >= 100.0:
		status_label.text = "Tu salud ya está completa."
		return
	medkits -= 1
	player_ref.heal(35.0)
	_save_inventory()
	_update_status()

func _eat_berry() -> void:
	if berries > 0:
		berries -= 1
		player_ref.eat_berry()
		_save_inventory()
		_update_status()

func _drink_water() -> void:
	if water > 0:
		water -= 1
		player_ref.drink_water()
		_save_inventory()
		_update_status()

func _craft_shelter() -> void:
	if wood < 4 or stone_count < 3:
		status_label.text = "Necesitas 4 madera y 3 piedra para el refugio."
		return
	wood -= 4
	stone_count -= 3
	_save_inventory()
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


func _cycle_build_piece(button: Button) -> void:
	build_index = (build_index + 1) % build_types.size()
	button.text = "PIEZA: " + build_types[build_index]

func _rotate_build_piece() -> void:
	build_rotation = (build_rotation + 1) % 4

func _piece_cost(kind: String) -> Dictionary:
	match kind:
		"CIMIENTO": return {"wood": 2, "stone": 1}
		"PARED": return {"wood": 3, "stone": 0}
		"PUERTA": return {"wood": 4, "stone": 0}
		"VENTANA": return {"wood": 3, "stone": 0}
		"TECHO": return {"wood": 3, "stone": 1}
	return {"wood": 0, "stone": 0}

func _place_build_piece() -> void:
	var kind: String = build_types[build_index]
	var cost := _piece_cost(kind)
	if wood < cost.wood or stone_count < cost.stone:
		status_label.text = "Materiales insuficientes para " + kind + "."
		return
	wood -= cost.wood
	stone_count -= cost.stone
	var forward := -player_ref.global_transform.basis.z
	var raw := player_ref.global_position + forward * 3.5
	var snapped := Vector3(round(raw.x / 2.0) * 2.0, 0.0, round(raw.z / 2.0) * 2.0)
	var data := {"kind": kind, "position": snapped, "rotation": build_rotation}
	_create_build_piece(data)
	built_pieces.append(data)
	_save_buildings()
	_save_inventory()
	_update_status()

func _create_build_piece(data: Dictionary) -> void:
	var kind: String = data.kind
	var root := Node3D.new()
	root.name = "Pieza_" + kind
	root.position = data.position
	root.rotation.y = float(data.rotation) * PI * 0.5
	add_child(root)
	var wood_mat := Color(0.39, 0.24, 0.13)
	var stone_mat := Color(0.36, 0.39, 0.43)
	match kind:
		"CIMIENTO":
			_add_shelter_piece(root, Vector3(0,0.15,0), Vector3(2,0.3,2), stone_mat)
		"PARED":
			_add_shelter_piece(root, Vector3(0,1.25,0), Vector3(2,2.5,0.22), wood_mat)
		"PUERTA":
			_add_shelter_piece(root, Vector3(-0.72,1.25,0), Vector3(0.56,2.5,0.22), wood_mat)
			_add_shelter_piece(root, Vector3(0.72,1.25,0), Vector3(0.56,2.5,0.22), wood_mat)
			_add_shelter_piece(root, Vector3(0,2.3,0), Vector3(0.88,0.4,0.22), wood_mat)
		"VENTANA":
			_add_shelter_piece(root, Vector3(-0.78,1.25,0), Vector3(0.44,2.5,0.22), wood_mat)
			_add_shelter_piece(root, Vector3(0.78,1.25,0), Vector3(0.44,2.5,0.22), wood_mat)
			_add_shelter_piece(root, Vector3(0,0.3,0), Vector3(1.12,0.6,0.22), wood_mat)
			_add_shelter_piece(root, Vector3(0,2.2,0), Vector3(1.12,0.6,0.22), wood_mat)
		"TECHO":
			_add_shelter_piece(root, Vector3(0,2.55,0), Vector3(2.2,0.25,2.2), wood_mat)

func _save_buildings() -> void:
	var data := ConfigFile.new()
	for i in range(built_pieces.size()):
		data.set_value("pieces", str(i), built_pieces[i])
	data.set_value("meta", "count", built_pieces.size())
	data.save("user://aiko_buildings.cfg")

func _load_buildings() -> void:
	var data := ConfigFile.new()
	if data.load("user://aiko_buildings.cfg") != OK:
		return
	var count := int(data.get_value("meta", "count", 0))
	for i in range(count):
		var piece = data.get_value("pieces", str(i), {})
		if piece is Dictionary and piece.has("kind") and piece.has("position"):
			built_pieces.append(piece)
			_create_build_piece(piece)

func _demolish_nearest() -> void:
	if built_pieces.is_empty():
		status_label.text = "No hay piezas para demoler."
		return
	var nearest_index := -1
	var nearest_distance := 4.5
	for i in range(built_pieces.size()):
		var distance: float = player_ref.global_position.distance_to(built_pieces[i].position)
		if distance < nearest_distance:
			nearest_distance = distance
			nearest_index = i
	if nearest_index == -1:
		status_label.text = "Acércate a una pieza para demolerla."
		return
	var removed: Dictionary = built_pieces[nearest_index]
	for child in get_children():
		if child is Node3D and child.name == "Pieza_" + str(removed.kind) and child.position.distance_to(removed.position) < 0.1:
			child.queue_free()
			break
	var refund := _piece_cost(str(removed.kind))
	wood += int(refund.wood / 2)
	stone_count += int(refund.stone / 2)
	built_pieces.remove_at(nearest_index)
	_save_buildings()
	_save_inventory()
	_update_status()

func _jump_player() -> void:
	if player_ref.is_on_floor():
		player_ref.velocity.y = 5.0

func _update_status() -> void:
	if status_label:
		status_label.text = "Nivel: %d  XP: %d  Puntos: %d\\nAtaque: %.0f  Salud: %.0f/%.0f\\nMadera: %d  Piedra: %d  Bayas: %d  Agua: %d\\nHacha: %d usos  Pico: %d usos  Reliquias: %d\\nHambre: %d  Sed: %d" % [player_level, experience, skill_points, player_ref.attack_power, player_ref.health, player_ref.max_health, wood, stone_count, berries, water, axe_durability, pickaxe_durability, relics, int(player_ref.hunger), int(player_ref.thirst)]
