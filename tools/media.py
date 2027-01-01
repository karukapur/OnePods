"""Stage OnePods gesture sounds for review without changing Android resources."""

import math
import wave
from array import array
from pathlib import Path

root = Path(__file__).resolve().parents[1] / "artifacts/sounds"
(root / "raw").mkdir(parents=True, exist_ok=True)

for name,hz in [('blip_no',510),('confirm_yes',750),('confirm_no',390)]:
    with wave.open(str(root/'raw'/f'{name}.wav'),'wb') as out:
        out.setparams((1,2,24000,0,'NONE',''))
        out.writeframes(array('h',(round(3600*math.sin(2*math.pi*hz*i/24000)*math.sin(math.pi*i/3600)**2) for i in range(3600))).tobytes())
