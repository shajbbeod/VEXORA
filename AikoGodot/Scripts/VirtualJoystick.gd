extends Control

signal vector_changed(value: Vector2)
var active := false
var center := Vector2.ZERO
var knob := Vector2.ZERO
var radius := 62.0

func _ready() -> void:
	custom_minimum_size = Vector2(150,150)
	center = size * 0.5
	knob = center
	queue_redraw()

func _gui_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch or event is InputEventMouseButton:
		if event.pressed:
			active = true
			_update_knob(event.position)
		else:
			active = false
			knob = center
			vector_changed.emit(Vector2.ZERO)
			queue_redraw()
	elif (event is InputEventScreenDrag or event is InputEventMouseMotion) and active:
		_update_knob(event.position)

func _update_knob(position: Vector2) -> void:
	var delta := position - center
	knob = center + delta.limit_length(radius)
	vector_changed.emit(Vector2((knob.x-center.x)/radius,(knob.y-center.y)/radius))
	queue_redraw()

func _draw() -> void:
	draw_circle(center, radius, Color(0.05,0.07,0.12,0.48))
	draw_arc(center, radius, 0, TAU, 48, Color(0.8,0.85,1,0.7), 3.0)
	draw_circle(knob, 27, Color(0.7,0.78,1,0.8))
