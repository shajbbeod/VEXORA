extends CharacterBody3D

signal survival_changed

const SPEED := 6.0
const JUMP_VELOCITY := 5.0
var camera_pivot: Node3D
var camera: Camera3D
var look_touch_index := -1
var look_last_position := Vector2.ZERO
var camera_sensitivity := 0.006
var camera_pitch := -0.28
var health := 100.0
var max_health := 100.0
var attack_power := 35.0
var virtual_move := Vector2.ZERO
var stamina := 100.0
var hunger := 100.0
var thirst := 100.0
var survival_tick := 0.0
var save_timer := 0.0

func _ready() -> void:
	_ensure_input_actions()
	_build_character()
	load_survival()
	camera_pivot = Node3D.new()
	camera_pivot.position = Vector3(0,2.0,0)
	add_child(camera_pivot)
	camera = Camera3D.new()
	camera.position = Vector3(0,3.2,7.5)
	camera_pivot.rotation.x = camera_pitch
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
	_survival_update(delta)
	if health <= 0.0:
		velocity = Vector3.ZERO
		return
	if not is_on_floor():
		velocity.y -= 9.8 * delta
	var input := Vector2.ZERO
	input = Input.get_vector("move_left","move_right","move_forward","move_back")
	if virtual_move.length() > 0.08:
		input = virtual_move
	if input.length() > 0.08:
		var camera_basis := camera_pivot.global_transform.basis
		var direction := (camera_basis.x * input.x + camera_basis.z * input.y)
		direction.y = 0.0
		direction = direction.normalized()
		velocity.x = direction.x * SPEED
		velocity.z = direction.z * SPEED
		rotation.y = lerp_angle(rotation.y, atan2(-direction.x,-direction.z), delta * 9.0)
	else:
		velocity.x = move_toward(velocity.x,0,SPEED*delta*5)
		velocity.z = move_toward(velocity.z,0,SPEED*delta*5)
	if Input.is_action_just_pressed("ui_accept") and is_on_floor():
		velocity.y = JUMP_VELOCITY
	move_and_slide()

func _survival_update(delta: float) -> void:
	survival_tick += delta
	save_timer += delta
	if survival_tick >= 5.0:
		survival_tick = 0.0
		hunger = maxf(0.0, hunger - 0.7)
		thirst = maxf(0.0, thirst - 1.0)
		if hunger <= 0.0 or thirst <= 0.0:
			health = maxf(0.0, health - 2.0)
		survival_changed.emit()
	if save_timer >= 15.0:
		save_timer = 0.0
		save_survival()

func eat_berry() -> void:
	hunger = minf(100.0, hunger + 22.0)
	survival_changed.emit()

func drink_water() -> void:
	thirst = minf(100.0, thirst + 25.0)
	survival_changed.emit()

func save_survival() -> void:
	var data := ConfigFile.new()
	data.set_value("survival","health",health)
	data.set_value("survival","max_health",max_health)
	data.set_value("survival","hunger",hunger)
	data.set_value("survival","thirst",thirst)
	data.save("user://aiko_survival.cfg")

func load_survival() -> void:
	var data := ConfigFile.new()
	if data.load("user://aiko_survival.cfg") == OK:
		health = float(data.get_value("survival","health",100.0))
		max_health = float(data.get_value("survival","max_health",100.0))
		hunger = float(data.get_value("survival","hunger",100.0))
		thirst = float(data.get_value("survival","thirst",100.0))

func set_virtual_move(value: Vector2) -> void:
	virtual_move = value.limit_length(1.0)

func heal(amount: float) -> void:
	health = minf(max_health, health + amount)
	survival_changed.emit()

func take_damage(amount: float) -> void:
	health = maxf(0.0, health - amount)
	survival_changed.emit()

func attack() -> void:
	var from := camera.global_position
	var to := from + (-camera.global_transform.basis.z * 4.0)
	var query := PhysicsRayQueryParameters3D.create(from, to)
	query.exclude = [get_rid()]
	var result := get_world_3d().direct_space_state.intersect_ray(query)
	if result and result.collider and result.collider.is_in_group("enemies"):
		result.collider.take_damage(attack_power)

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		if event.pressed and event.position.x > get_viewport().get_visible_rect().size.x * 0.48 and look_touch_index == -1:
			look_touch_index = event.index
			look_last_position = event.position
		elif not event.pressed and event.index == look_touch_index:
			look_touch_index = -1
	elif event is InputEventScreenDrag and event.index == look_touch_index:
		_rotate_camera(event.relative)
	elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_RIGHT):
		_rotate_camera(event.relative)

func _rotate_camera(delta: Vector2) -> void:
	camera_pivot.rotation.y -= delta.x * camera_sensitivity
	camera_pitch = clampf(camera_pitch - delta.y * camera_sensitivity, -0.85, 0.18)
	camera_pivot.rotation.x = camera_pitch

func _notification(what: int) -> void:
	if what == NOTIFICATION_PREDELETE:
		save_survival()

func _ensure_input_actions() -> void:
	var bindings := {
		"move_left": KEY_A,
		"move_right": KEY_D,
		"move_forward": KEY_W,
		"move_back": KEY_S
	}
	for action in bindings:
		if not InputMap.has_action(action):
			InputMap.add_action(action)
		var key_event := InputEventKey.new()
		key_event.physical_keycode = bindings[action]
		if not InputMap.action_has_event(action, key_event):
			InputMap.action_add_event(action, key_event)
