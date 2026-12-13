# ที่มาของเสียง
- `towers/shoot/ice.wav`, `towers/hit/ice.wav`: ตัดจาก "Iced Magic 6" โดย yodguard (Pixabay)
- `boss/guardian_die.wav`: ใช้ "Monster Demon Voice Death Defeat Scream" โดย phatphrogstudio (Pixabay)
- `ui_click.wav`: "Mouse Click" โดย matthewvakaliuk73627 (Pixabay)
- `boss/icequeen_laugh.wav`: "Witch Laugh" โดย Dragon Studio (Pixabay)
- `boss/salamander_laugh.wav`: "Scary Laugh" โดย oliper18 (Pixabay)
- `boss/skeleton_laugh.wav`: "Mischievous Laugh" โดย Universfield (Pixabay)
- `boss/ogre_laugh.wav`: "Demon Laugh 3" โดย pantoman (Pixabay)
- `boss/guardian_laugh.wav`: "Evil Laugh with Reverb" โดย Dragon Studio (Pixabay)
- `defeat.wav`: "Violin Lose 4" โดย floraphonic (Pixabay)
- `victory.wav`: "Win Jingle" โดย chisper (Pixabay)
- `coin.wav`: "Coin" โดย chieuk (Pixabay)
- Pixabay Content License: ใช้ในเกมได้ฟรี ไม่บังคับใส่เครดิต
- เสียงอื่นทั้งหมดสังเคราะห์ขึ้นเอง

# เสียงหัวเราะตอนแพ้
- เล่น `boss/<บอส>_laugh.wav` ครั้งเดียวตอนหน้า Defeat ขึ้น ตามบอสของด่านนั้น (icequeen, salamander, skeleton, ogre, guardian)
- `ui_click.wav`: คลิกปุ่มทั่วไป (เบากว่าเสียงอื่น เพราะกดบ่อย)

# เสียงจบด่านและเงิน
- `victory.wav`: เล่นครั้งเดียวตอนหน้า Victory ขึ้น (หยุดเพลงประจำแมพก่อน)
- `defeat.wav`: เล่นครั้งเดียวตอนหน้า Defeat ขึ้น แล้วตามด้วย `boss/<บอส>_laugh.wav` (เว้นประมาณ 0.3 วิ หรือเล่นพร้อมกันก็ได้)
- `coin.wav`: ได้เงินตอนศัตรูตาย / ขายป้อม เบากว่าเสียงอื่น ถ้าศัตรูตายพร้อมกันหลายตัว ให้เล่นไม่เกิน 1 ครั้งต่อ 0.1 วิ
