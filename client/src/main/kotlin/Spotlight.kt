import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec3
import vision.gears.webglmath.Vec4

class Spotlight( vararg programs : Program) : UniformProvider("spotlight") {

	val position by Vec3(0.0f, 1.0f, 0.0f)
	val direction by Vec3(0.0f, -1.0f, 0.0f)
	val powerDensity by Vec3(1.0f, 1.0f, 1.0f)
	val ambient by Vec3(0.05f, 0.05f, 0.05f)

	init{
		addComponentsAndGatherUniforms(*programs)
	}

}