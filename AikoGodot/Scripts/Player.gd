extends CharacterBody3D

const SPEED := 6.0
const JUMP_VELOCITY := 5.0
var camera_pivot: Node3D
var camera: Camera3D
var touch_origin := Vector2.ZERO
var active_touch := -1
var health := 100.0

func _ready() -> void:
	_build_character()
	camera_pivot = Node3D.new()
	camera_pivot.position = Vector3(0,2.0,0)
	add_child(camera_pivot)
	camera = Camera3D.new()
	camera.position = Vector3(0,3.2,7.5)
	camera.rotation_degrees.x = -16
	camera.current = true
	camera_pivot.add_child(camera)

func _build_character() -> void:
	var body := MeshInstance3D.new()
	var capsule := CapsuleMesh.new()
	capsule.radius = 0.48
	capsule.height = 1.9
	body.mesh = capsule
	body.position.y = 0.95
	var material := StandardMaterial3D.new()
	material.albedo_color = Color(0.72,0.35,0.78)
	body.material_override = material
	add_child(body)
	var head := MeshInstance3D.new()
	var sphere := SphereMesh.new()
	sphere.radius = 0.38
	sphere.height = 0.76
	head.mesh = sphere
	head.position = Vector3(0,2.05,0)
	var skin := StandardMaterial3D.new()
	skin.albedo_color = Color(0.95,0.72,0.67)
	head.material_override = skin
	add_child(head)
	var collision := CollisionShape3D.new()
	var shape := CapsuleShape3D.new()
	shape.radius = 0.48
	shape.height = 1.9
	collision.shape = shape
	collision.position.y = 0.95
	add_child(collision)

func _physics_process(delta: float) -> void:
	if not is_on_floor():
		velocity.y -= 9.8 * delta
	var input := Vector2.ZERO
	input = Input.get_vector("move_left","move_right","move_forward","move_back")
	if active_touch != -1:
		var drag := (get_viewport().get_mouse_position() - touch_origin) / 65.0
		input = Vector2(clampf(drag.x,-1,1),clampf(drag.y,-1,1))
	if input.length() > 0.08:
		var direction := Vector3(input.x,0,input.y).normalized()
		velocity.x = direction.x * SPEED
		velocity.z = direction.z * SPEED
		rotation.y = lerp_angle(rotation.y, atan2(-direction.x,-direction.z), delta * 9.0)
	else:
		velocity.x = move_toward(velocity.x,0,SPEED*delta*5)
		velocity.z = move_toward(velocity.z,0,SPEED*delta*5)
	if Input.is_action_just_pressed("ui_accept") and is_on_floor():
		velocity.y = JUMP_VELOCITY
	move_and_slide()

func _input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		if event.pressed and event.position.x < get_viewport().get_visible_rect().size.x * 0.55:
			active_touch = event.index
			touch_origin = event.position
		elif not event.pressed and event.index == active_touch:
			active_touch = -1
	elif event is InputEventScreenDrag and event.index == active_touch:
		pass
