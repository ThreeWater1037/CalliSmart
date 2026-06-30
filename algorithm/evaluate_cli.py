import argparse
import contextlib
import json
import sys
from pathlib import Path

import cv2

import baidu_identify
import new_retrieve
import structure_evaluation


def evaluate(image_path: Path, font: int, output_dir: Path) -> dict:
    if not image_path.is_file():
        raise ValueError(f"Image does not exist: {image_path}")

    output_dir.mkdir(parents=True, exist_ok=True)
    base_dir = Path(__file__).resolve().parent
    numbers_path = base_dir / "numbers.txt"
    samples_dir = base_dir / "good"
    result_image = output_dir / "adjust.jpg"

    word = baidu_identify.character_identification(str(image_path))
    if not word:
        raise ValueError("OCR did not recognize any character")

    model_path = new_retrieve.find_image(str(numbers_path), word, str(samples_dir))
    if not model_path:
        raise ValueError(f"Character is not available in sample library: {word}")

    source_image = cv2.imread(str(image_path), 0)
    model_image = cv2.imread(str(model_path), 0)
    if source_image is None:
        raise ValueError(f"Could not read uploaded image: {image_path}")
    if model_image is None:
        raise ValueError(f"Could not read model image: {model_path}")

    iou_score, similarity_score, pearson_score, _ = structure_evaluation.preprocessing(
        source_image,
        model_image,
        output_path=str(result_image),
    )
    score = float((iou_score + similarity_score + pearson_score) / 3)

    return {
        "word": word,
        "score": score,
        "resultImage": str(result_image.resolve()),
        "font": font,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Evaluate a calligraphy image.")
    parser.add_argument("--image", required=True, help="Path to the uploaded image")
    parser.add_argument("--font", required=True, type=int, help="Font id from the web app")
    parser.add_argument("--output-dir", required=True, help="Directory for generated files")
    args = parser.parse_args()

    try:
        with contextlib.redirect_stdout(sys.stderr):
            result = evaluate(Path(args.image), args.font, Path(args.output_dir))
        print(json.dumps(result, ensure_ascii=False), flush=True)
        return 0
    except Exception as exc:
        print(str(exc), file=sys.stderr, flush=True)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
