extends Node3D

const PLAYER_SCRIPT = preload("res://Scripts/Player.gd")

func _ready() -> void:
	_build_environment()
	_build_player()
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
	add_child(player)

func _build_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var panel := Label.new()
	panel.text = "AIKO 3D   |   SUPERVIVENCIA\nExplora • Recolecta • Construye\nMueve el dedo por la pantalla para caminar"
	panel.position = Vector2(22,18)
	panel.add_theme_font_size_override("font_size",22)
	panel.add_theme_color_override("font_color",Color(1,1,1))
	layer.add_child(panel)
	var health := ProgressBar.new()
	health.name = "HealthBar"
	health.min_value = 0
	health.max_value = 100
	health.value = 100
	health.position = Vector2(22,112)
	health.size = Vector2(220,20)
	layer.add_child(health)
