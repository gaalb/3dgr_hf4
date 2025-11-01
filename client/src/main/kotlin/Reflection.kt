// Reflection.kt
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Mat4

class Reflection(vararg programs : Program) : UniformProvider("reflection") {
	val viewProjMatrix by Mat4()
	init { addComponentsAndGatherUniforms(*programs) }
}
