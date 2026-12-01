use jni::{JNIEnv, objects::{JFloatArray, JObject}, sys::{jboolean, jfloat, JNI_FALSE, JNI_TRUE}};

fn visible(x: f32, y: f32, sources: &[f32], radius: f32) -> bool {
    sources.chunks_exact(2).any(|p| {
        let dx = x - p[0]; let dy = y - p[1];
        dx * dx + dy * dy <= radius * radius
    })
}

#[no_mangle]
pub extern "system" fn Java_com_ventry_mapvision_NativeVision_isVisibleNative(
    env: JNIEnv, _object: JObject, x: jfloat, y: jfloat, sources: JFloatArray, radius: jfloat,
) -> jboolean {
    let Ok(len) = env.get_array_length(&sources) else { return JNI_FALSE; };
    if !(0..=20).contains(&len) || len % 2 != 0 { return JNI_FALSE; }
    let mut points = vec![0.0; len as usize];
    if env.get_float_array_region(&sources, 0, &mut points).is_err() { return JNI_FALSE; }
    if visible(x,y,&points,radius) { JNI_TRUE } else { JNI_FALSE }
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test] fn visibility() { assert!(visible(0.1,0.1,&[0.1,0.1],0.19)); assert!(!visible(0.8,0.8,&[0.1,0.1],0.19)); assert!(!visible(0.1,0.1,&[],0.19)); }
}
