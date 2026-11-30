# Source photographs

The following PNGs are 256×256 reductions of the original 1K diffuse JPGs,
used to generate the 64×64 atlas tiles in `res/test_room.bmp` and `res/lab_materials.bmp`. The lab atlas additionally uses tinted photographs for blue paint and checkerboard floor, and procedural lines for metal and light panels. Atlases are darkened and quantized to an 8-bit palette without dithering for J2ME.

- `chipped_concrete_256.png`: Chipped Concrete by Amal Kumar, Poly Haven,
  [source](https://polyhaven.com/a/chipped_concrete),
  [mirror original](https://github.com/zuujis-cc0/polyhaven-textures-concrete/blob/main/chipped_concrete/1k/chipped_concrete_diff_1k.jpg).
- `concrete_floor_03_256.png`: Concrete Floor 03 by Matterfield and Rob Tuytel,
  Poly Haven, [source](https://polyhaven.com/a/concrete_floor_03),
  [mirror original](https://github.com/zuujis-cc0/polyhaven-textures-concrete/blob/main/concrete_floor_03/1k/concrete_floor_03_diff_1k.jpg).

Poly Haven assets are dedicated to the public domain under CC0 1.0, as stated
in the [mirror's licence](https://github.com/zuujis-cc0/polyhaven-textures-concrete/blob/main/LICENSE)
and [asset listing](https://github.com/zuujis-cc0/polyhaven-textures-concrete).

The first chamber's floor, ceiling and wall tiles are cropped from the
user-provided `screenshots.png` (top-left image). They are low-resolution,
perspective-distorted samples rather than original texture files. Rights to
that reference image and the depicted game assets have not been established;
verify permission before distributing them.

The zombie and crawler atlases also use small crops from the characters in
`screenshots.png`. The crawler's face and exposed skin are approximated using
samples of the standing enemy because its own face is not clearly visible.
The user considers noncommercial use of the collage to be fair use; that
characterization has not been independently verified and may depend on the
jurisdiction and actual use.

Repeating laboratory wall, floor, ceiling, metal and pipe tiles are processed
by `tools/seamless.py`: opposite inset UV borders are blended and match after
8-bit quantization. The checkerboard floor is built separately with four sharp
squares across each 62-pixel tile; its pattern naturally repeats without
blurring the grout or light/dark squares. Standalone prop graphics such as lamps, doors and cabinets
are not intended as repeating surfaces and are not forced to be seamless.

The door surface blends the screenshot crop with a 256×256 reduction of
[Green Metal Rust](https://polyhaven.com/a/green_metal_rust), Poly Haven CC0;
[original diffuse image mirror](https://github.com/zuujis-cc0/polyhaven-textures-metal/blob/main/green_metal_rust/1k/green_metal_rust_diff_1k.jpg),
[mirror CC0 licence](https://github.com/zuujis-cc0/polyhaven-textures-metal/blob/main/LICENSE).
The frame, centre seam, hardware and kick plates are drawn by
`tools/make_door_texture.py`. The screenshot is a low-resolution reference;
the result is an approximation rather than a recovered original texture.

`tools/make_metro_level.py` creates the metro atlas from new procedural
train/door/light details, the CC0 concrete and metal photographs above, the
lab checker tile, and small brick/rubble crops from `screenshots.png`.
`preview2.png` is also a crop of that reference. The pale door is a baked
texture in a black chamber, not real bloom or dynamic illumination. This is a
visual reconstruction, not an extracted Paranoia map or texture set; rights
in the screenshot reference should be verified before redistribution.
