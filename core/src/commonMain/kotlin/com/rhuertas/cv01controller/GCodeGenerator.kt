package com.rhuertas.cv01controller

//This class express which part of an image stays in a canvas. It is a subset of the image
//For the full image, mins are 0 and sizes are its full width and height
data class ClippedArea(
    val minX : Float,
    val minY: Float,
    val sizeX : Float,
    val sizeY : Float,
)

fun clipImageToWorkspace(image: TargetImage, workspace: LaserWorkspaceSpecs): ClippedArea? {

    //Checks
    val clippedLeft = maxOf(0.0f, image.workspaceArea.x)
    val clippedBottom = maxOf(0.0f, image.workspaceArea.y)
    val clippedRight = minOf(workspace.width, image.workspaceArea.x+image.workspaceArea.width)
    val clippedTop = minOf(workspace.height, image.workspaceArea.y+image.workspaceArea.height)

    if (clippedLeft >= clippedRight || clippedBottom >= clippedTop) {
        return null
    }
    //Final values
    var minX = 0f
    var minY = 0f
    var sizeX = 0f
    var sizeY = 0f

    if( image.workspaceArea.x<0.0f ){
        minX = -image.workspaceArea.x
    }else {
        minX = 0.0f;
    }

    if( image.workspaceArea.y<0.0f ){
        minY = -image.workspaceArea.y
    }else {
        minY = 0.0f;
    }

    val imageRightMost = image.workspaceArea.x+image.workspaceArea.width;
    if( imageRightMost>workspace.width ){
        sizeX = workspace.width-image.workspaceArea.x
    }else {
        sizeX = image.workspaceArea.width
    }

    val imageUpperMost = image.workspaceArea.y+image.workspaceArea.height;
    if( imageUpperMost>workspace.height ){
        sizeY = workspace.height-image.workspaceArea.y
    }else {
        sizeY = image.workspaceArea.height
    }

    return ClippedArea(
        minX = minX,
        minY = minY,
        sizeX = sizeX,
        sizeY = sizeY
    )
}

fun generateGCode(project: LaserProject): String {
    val target = project.target ?: return "; No target image loaded\nG28\nM0\n"
    val clipped = clipImageToWorkspace(target, project.workspace) ?: return "; Image outside workspace bounds\nG28\nM0\n"

    val sb = StringBuilder()
    return sb.toString()
}
