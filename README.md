# Perlin Noise Terrain

An animated 2D terrain map built on Perlin noise that I implemented from scratch in Java. The noise height at each pixel picks a terrain texture: ocean, shallow water, sand, dirt, grass, rock or snow. Neighboring bands blend smoothly into each other.

![Animated terrain map](docs/terrain.gif)

## How it works

1. **Gradient grid:** a 10 × 10 grid of random unit vectors (gradients) is generated from a fixed seed.
2. **Noise per pixel:** each pixel takes dot products with its four surrounding gradients. The results are eased with the quintic fade curve `6t^5 - 15t^4 + 10t^3` and combined with bilinear interpolation.
3. **Terrain mapping:** heights are normalized to 0–1 and split into 7 bands, each drawn from its own texture. Pixels near a band edge mix the two textures for a soft transition.
4. **Animation:** the gradient vectors slowly rotate every frame, so coastlines and mountains shift and morph in real time. White lines show the gradient vectors.

![Close-up of terrain bands blending, with gradient vectors visible](docs/closeup.gif)

## Run it

Requires a Java JDK (8 or newer). Run from the repository root so the `textures/` folder is found:

```
javac -d out src/*.java
java -cp out Main
```
