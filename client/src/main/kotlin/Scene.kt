import org.w3c.dom.HTMLCanvasElement
import org.khronos.webgl.WebGLRenderingContext as GL
import vision.gears.webglmath.*
import kotlin.js.Date
import kotlin.math.*

class Scene(
	val gl: WebGL2RenderingContext
) : UniformProvider("scene") {
	lateinit var defaultFramebuffer: DefaultFramebuffer
	// Skybox
	val vsQuad = Shader(gl, GL.VERTEX_SHADER, "quad-vs.glsl")
	val fsBackground = Shader(gl, GL.FRAGMENT_SHADER, "background-fs.glsl")
	val quadGeometry = TexturedQuadGeometry(gl, z = 0.99999f)
	val backgroundProgram = Program(gl, vsQuad, fsBackground)
	val backgroundMaterial = Material(backgroundProgram)
	val skyCubeTexture = TextureCube(
		gl,
		"media/skycube/px.png", "media/skycube/nx.png",
		"media/skycube/py.png", "media/skycube/ny.png",
		"media/skycube/pz.png", "media/skycube/nz.png"
	)
	init {
		backgroundMaterial["envTexture"]?.set(skyCubeTexture)
	}
	val backgroundMesh = Mesh(backgroundMaterial, quadGeometry)

	val fsNormalMapping = Shader(gl, GL.FRAGMENT_SHADER, "normal-map-fs.glsl")
	val vsTransform = Shader(gl, GL.VERTEX_SHADER, "transform-vs.glsl")
	val gameObjectProgram = Program(gl, vsTransform, fsNormalMapping)
	val gameObjects = ArrayList<GameObject>()

	val slowpokeNormal = Texture2D(gl, "media/slowpoke/normal.jpg")
	val chevyNormal = Texture2D(gl, "media/chevy/normal.jpg")

	// Slowpoke
	val slowpokeTexture = Texture2D(gl, "media/slowpoke/YadonDh.png")
	val slowpokeEyeTexture = Texture2D(gl, "media/slowpoke/YadonEyeDh.png")
	val slowpokeMaterial = Material(gameObjectProgram).apply {
		this["kd"]?.set(Vec3(0.8f, 0.8f, 0.8f))
		this["ks"]?.set(Vec3(0.3f, 0.3f, 0.3f))
		this["shininess"]?.set(30f)
		this["diffuseTexture"]?.set(slowpokeTexture)
		this["normalTexture"]?.set(slowpokeNormal)
	}
	val slowpokeEyeMaterial = Material(gameObjectProgram).apply {
		this["kd"]?.set(Vec3(0.8f, 0.8f, 0.8f))
		this["ks"]?.set(Vec3(0.3f, 0.3f, 0.3f))
		this["shininess"]?.set(30f)
		this["diffuseTexture"]?.set(slowpokeEyeTexture)
		this["normalTexture"]?.set(slowpokeNormal)
	}
	val jsonLoader = JsonLoader()
	val slowpokeGeometries = jsonLoader.loadGeometries(
		gl,
		"media/slowpoke/slowpoke.json"
	)
	val slowpokeMeshes = arrayOf(
		Mesh(slowpokeMaterial, slowpokeGeometries[0]),
		Mesh(slowpokeEyeMaterial, slowpokeGeometries[1])
	)
	val slowpoke = GameObject(*slowpokeMeshes).apply {
		position.set(10f, 5f)
		gameObjects += this
	}

	//chevy
	val rearAxle = 11f
	val frontAxle = 14f
	val wheelFromCenter = 7f
	val axleHeight = 3f
	val carScale = 0.4f
	val carTexture = Texture2D(gl, "media/chevy/chevy.png")
	val carMaterial = Material(gameObjectProgram).apply {
		this["kd"]?.set(Vec3(0.8f, 0.8f, 0.8f))
		this["ks"]?.set(Vec3(0.3f, 0.3f, 0.3f))
		this["shininess"]?.set(30f)
		this["diffuseTexture"]?.set(carTexture)
		this["normalTexture"]?.set(chevyNormal)
	}
	val chassisGeometry = jsonLoader.loadGeometries(gl,"media/chevy/chassis.json")[0]
	val wheelGeometry = jsonLoader.loadGeometries(gl,"media/chevy/wheel.json")[0]
	val chassis = GameObject(Mesh(carMaterial, chassisGeometry)).apply {
		scale.set(carScale, carScale, carScale)
		position.set(-10f, 8f, -1f)
		gameObjects += this
	}
	val frontRight = GameObject(Mesh(carMaterial, wheelGeometry)).apply {
		position.set(wheelFromCenter, -axleHeight, frontAxle)
		parent = chassis
		gameObjects += this
	}
	val frontLeft = GameObject(Mesh(carMaterial, wheelGeometry)).apply {
		position.set(-wheelFromCenter, -axleHeight, frontAxle)
		parent = chassis
		gameObjects += this
	}
	val backRight = GameObject(Mesh(carMaterial, wheelGeometry)).apply {
		position.set(wheelFromCenter, -axleHeight, -rearAxle)
		parent = chassis
		gameObjects += this
	}
	val backLeft = GameObject(Mesh(carMaterial, wheelGeometry)).apply {
		position.set(-wheelFromCenter, -axleHeight, -rearAxle)
		parent = chassis
		gameObjects += this
	}

	//LIGHT
	val radius = 50f
	val height = 7.5f
	val angularSpeed = 1f
	val lights = Array<Light>(2) { Light(it) }
	init {
		lights[0].position.set(radius, 10f, 0f)
		lights[0].direction.set(-2f, 0f, 0f).normalize()
		lights[0].powerDensity.set(2500f, 2500f, 2500f)
		lights[1].position.set(0f, radius, 0f)
		lights[1].direction.set(0f, -1f, 0f).normalize()
		lights[1].powerDensity.set(400f, 400f, 400f)
		lights[1].ambient.set(0.01f, 0.01f, 0.01f)
	}

	// CAMERA
	val camera = PerspectiveCamera(*Program.all).apply {
		position.set(0.0f, 20.0f, 30.0f)
		pitch = -0.4f
	}

	//Mirror
	lateinit var mirrorFramebuffer: Framebuffer
	val fsMirror = Shader(gl, GL.FRAGMENT_SHADER, "mirror-fs.glsl")
	val mirrorProgram = Program(gl, vsTransform, fsMirror)
	val planeMaterial = Material(mirrorProgram)
	val planeGeometry = TexturedQuadGeometry(gl)
	val planeMesh = Mesh(planeMaterial, planeGeometry)
	val plane = GameObject(planeMesh).apply {
		scale.set(100f, 100f, 1f)
		position.set(0f, -5f, 0f)
		pitch = -PI.toFloat() / 2f
		gameObjects += this
	}
	val reflectionCamera = PerspectiveCamera(*Program.all)

	fun updateReflectionCamera(camera: PerspectiveCamera) {
		val y0 = plane.position.y
		reflectionCamera.position.set(camera.position.x, 2f*y0 - camera.position.y, camera.position.z)
		reflectionCamera.yaw   = camera.yaw
		reflectionCamera.pitch = -camera.pitch
		reflectionCamera.roll  = -camera.roll
		reflectionCamera.fov = camera.fov
		reflectionCamera.aspect = camera.aspect
		reflectionCamera.nearPlane = camera.nearPlane
		reflectionCamera.farPlane  = camera.farPlane
		reflectionCamera.update()
	}

	fun setMirrorTexture(camera: PerspectiveCamera) {
		updateReflectionCamera(camera)
		mirrorFramebuffer.bind(gl)
		gl.clearColor(0.0f, 0.0f, 0.0f, 1.0f)
		gl.clearDepth(1.0f)
		gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT)
		gl.disable(GL.DEPTH_TEST)
		backgroundMesh.draw(reflectionCamera)
		gl.enable(GL.DEPTH_TEST)
		gameObjects.forEach { it.update() }
		gameObjects.forEach {
			if (it != plane) {
				it.draw( reflectionCamera, *lights )
			}
		}
		defaultFramebuffer.bind(gl)
	}

	// Rearview
	lateinit var rearViewFramebuffer: Framebuffer
	val rearViewGeometry = TexturedQuadGeometry(gl, Vec2(-0.25f, 0.5f), Vec2(0.25f, 1f), 0.00001f)
	val fsRearView = Shader(gl, GL.FRAGMENT_SHADER, "rearview-fs.glsl")
	val rearViewProgram = Program(gl, vsQuad, fsRearView)
	val rearViewMaterial = Material(rearViewProgram)
	val rearViewMesh = Mesh(rearViewMaterial, rearViewGeometry)
	val rearViewCamera = PerspectiveCamera(*Program.all)

	fun updateRearViewCamera(camera: PerspectiveCamera) {
		rearViewCamera.position.set(camera.position)
		rearViewCamera.yaw   = camera.yaw + PI.toFloat()
		rearViewCamera.pitch = -camera.pitch
		rearViewCamera.roll  = camera.roll
		rearViewCamera.fov = camera.fov
		rearViewCamera.aspect = camera.aspect
		rearViewCamera.nearPlane = camera.nearPlane
		rearViewCamera.farPlane  = camera.farPlane
		rearViewCamera.update()
	}

	fun setRearViewTexture(camera: PerspectiveCamera) {
		updateRearViewCamera(camera)
		rearViewFramebuffer.bind(gl)
		gl.clearColor(0.0f, 0.0f, 0.0f, 1.0f)
		gl.clearDepth(1.0f)
		gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT)
		gl.disable(GL.DEPTH_TEST)
		backgroundMesh.draw(rearViewCamera)
		gl.enable(GL.DEPTH_TEST)
		gameObjects.forEach { it.update() }
		gameObjects.forEach {
			it.draw( rearViewCamera, *lights )
		}
		defaultFramebuffer.bind(gl)
	}



	val timeAtFirstFrame = Date().getTime()
	var timeAtLastFrame = timeAtFirstFrame

	init {
		gl.enable(GL.DEPTH_TEST)
		addComponentsAndGatherUniforms(*Program.all)
	}


	fun resize(gl: WebGL2RenderingContext, canvas: HTMLCanvasElement) {
		gl.viewport(0, 0, canvas.width, canvas.height)
		camera.setAspectRatio(canvas.width.toFloat() / canvas.height.toFloat())
		defaultFramebuffer = DefaultFramebuffer(canvas.width, canvas.height)

		reflectionCamera.setAspectRatio(canvas.width.toFloat() / canvas.height.toFloat())
		mirrorFramebuffer = Framebuffer(
			gl,
			targetCount = 1,
			width = canvas.width,
			height = canvas.height
		)
		planeMaterial["diffuseTexture"]?.set(mirrorFramebuffer.targets[0])

		rearViewCamera.setAspectRatio(canvas.width.toFloat() / canvas.height.toFloat())
		rearViewFramebuffer = Framebuffer(
			gl,
			targetCount = 1,
			width = canvas.width,
			height = canvas.height
		)
		rearViewMaterial["diffuseTexture"]?.set(rearViewFramebuffer.targets[0])
	}

	fun clearDefaultFrameBuffer() {
		defaultFramebuffer.bind(gl)
		gl.clearColor(0.3f, 0.0f, 0.3f, 1.0f)
		gl.clearDepth(1.0f)
		gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT)
	}

	fun update(gl: WebGL2RenderingContext, keysPressed: Set<String>) {

		val timeAtThisFrame = Date().getTime()
		val dt = (timeAtThisFrame - timeAtLastFrame).toFloat() / 1000.0f
		val t = (timeAtThisFrame - timeAtFirstFrame).toFloat() / 1000.0f
		timeAtLastFrame = timeAtThisFrame

		camera.move(dt, keysPressed)

		val lx = radius * cos(angularSpeed * t)
		val lz = radius * sin(angularSpeed * t)
		lights[0].position.set(lx, height, lz)
		lights[0].direction.set((Vec3(0f, height, 0f) - lights[0].position).normalize())

		gameObjects.forEach { it.update() }
		setMirrorTexture(camera)

		clearDefaultFrameBuffer()

		backgroundMesh.draw(camera)
		gameObjects.forEach { it.draw( camera, *lights ) }

		setMirrorTexture(rearViewCamera)
		setRearViewTexture(camera)
		rearViewMesh.draw(camera)


	}
}
