-- Add missing Girar Market items without overwriting any existing records.
USE grocerystore;
SET NAMES utf8mb4;
START TRANSACTION;
INSERT INTO categories(name,description) SELECT 'Coffee & Tea','Coffee & Tea from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Coffee & Tea');
INSERT INTO categories(name,description) SELECT 'Spices','Spices from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Spices');
INSERT INTO categories(name,description) SELECT 'Grains & Pulses','Grains & Pulses from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Grains & Pulses');
INSERT INTO categories(name,description) SELECT 'Bakery','Bakery from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Bakery');
INSERT INTO categories(name,description) SELECT 'Pantry','Pantry from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Pantry');
INSERT INTO categories(name,description) SELECT 'Snacks','Snacks from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Snacks');
INSERT INTO categories(name,description) SELECT 'Fresh Produce','Fresh Produce from Girar Market' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name='Fresh Produce');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Yirgacheffe Coffee',16.99,(SELECT MIN(category_id) FROM categories WHERE name='Coffee & Tea'),'A fragrant coffee from southern Ethiopia. Serve it with a small bowl of kolo.','Coffee','coffee.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Yirgacheffe Coffee' OR image_url='coffee.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Berbere Spice',8.99,(SELECT MIN(category_id) FROM categories WHERE name='Spices'),'A warm, red chili blend for misir wat, marinades and slow cooked stews.','Spice blends','berbere.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Berbere Spice' OR image_url='berbere.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Teff Flour',12.99,(SELECT MIN(category_id) FROM categories WHERE name='Grains & Pulses'),'Finely milled teff for homemade injera, pancakes or porridge.','Flour','teff.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Teff Flour' OR image_url='teff.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Injera',6.99,(SELECT MIN(category_id) FROM categories WHERE name='Bakery'),'Soft, tangy flatbread for sharing with shiro or lentil stew.','Bread','injera.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Injera' OR image_url='injera.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Sidama Coffee',15.49,(SELECT MIN(category_id) FROM categories WHERE name='Coffee & Tea'),'Smooth Ethiopian coffee for a morning brew or an afternoon coffee ceremony.','Coffee','sidama.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Sidama Coffee' OR image_url='sidama.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Ethiopian Black Tea',5.49,(SELECT MIN(category_id) FROM categories WHERE name='Coffee & Tea'),'Brew with ginger or a pinch of korerima for a warming cup of shai.','Tea','tea.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Ethiopian Black Tea' OR image_url='tea.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Highland Honey',10.99,(SELECT MIN(category_id) FROM categories WHERE name='Pantry'),'Golden honey to drizzle over fresh dabo or stir into tea.','Honey','honey.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Highland Honey' OR image_url='honey.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Mitmita',7.49,(SELECT MIN(category_id) FROM categories WHERE name='Spices'),'A fiery red seasoning for eggs, lentils and kitfo.','Spice blends','mitmita.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Mitmita' OR image_url='mitmita.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Korerima',9.49,(SELECT MIN(category_id) FROM categories WHERE name='Spices'),'Aromatic Ethiopian cardamom for stews and spiced butter.','Spices','korerima.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Korerima' OR image_url='korerima.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Ground Turmeric',4.99,(SELECT MIN(category_id) FROM categories WHERE name='Spices'),'Earthy golden spice for kik alicha and seasoned rice.','Spices','turmeric.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Ground Turmeric' OR image_url='turmeric.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Shiro Flour',9.99,(SELECT MIN(category_id) FROM categories WHERE name='Grains & Pulses'),'Seasoned chickpea flour for a smooth, rich shiro stew.','Flour','shiro.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Shiro Flour' OR image_url='shiro.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Red Lentils',4.99,(SELECT MIN(category_id) FROM categories WHERE name='Grains & Pulses'),'Split lentils for a pot of misir wat with berbere and onion.','Pulses','lentils.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Red Lentils' OR image_url='lentils.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Yellow Split Peas',4.49,(SELECT MIN(category_id) FROM categories WHERE name='Grains & Pulses'),'Simmer with turmeric, garlic and ginger for kik alicha.','Pulses','peas.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Yellow Split Peas' OR image_url='peas.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Ambasha Bread',6.49,(SELECT MIN(category_id) FROM categories WHERE name='Bakery'),'A round, patterned loaf to tear and share with tea.','Bread','dabo.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Ambasha Bread' OR image_url='dabo.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Lentil Sambusas',7.99,(SELECT MIN(category_id) FROM categories WHERE name='Snacks'),'Crisp triangular pastries filled with seasoned lentils.','Savory snacks','sambusa.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Lentil Sambusas' OR image_url='sambusa.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Dabo Kolo',5.99,(SELECT MIN(category_id) FROM categories WHERE name='Snacks'),'Crunchy little bites of baked dough for coffee breaks.','Savory snacks','dabokolo.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Dabo Kolo' OR image_url='dabokolo.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Roasted Kolo',6.49,(SELECT MIN(category_id) FROM categories WHERE name='Snacks'),'A toasted barley snack to share during a coffee ceremony.','Savory snacks','kolo.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Roasted Kolo' OR image_url='kolo.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Niter Kibbeh',13.99,(SELECT MIN(category_id) FROM categories WHERE name='Pantry'),'Ethiopian spiced clarified butter for sautéing greens or finishing stews.','Cooking fats','kibbeh.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Niter Kibbeh' OR image_url='kibbeh.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Niger Seed Oil',11.99,(SELECT MIN(category_id) FROM categories WHERE name='Pantry'),'A nutty cooking oil for vegetables and dressings.','Cooking fats','oil.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Niger Seed Oil' OR image_url='oil.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Dried Koseret',5.49,(SELECT MIN(category_id) FROM categories WHERE name='Spices'),'Fragrant dried leaves traditionally used to season niter kibbeh.','Herbs','koseret.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Dried Koseret' OR image_url='koseret.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Ayib',7.99,(SELECT MIN(category_id) FROM categories WHERE name='Pantry'),'Mild, crumbly cheese to serve alongside spicy stews.','Dairy','ayib.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Ayib' OR image_url='ayib.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Injera Chips',4.99,(SELECT MIN(category_id) FROM categories WHERE name='Snacks'),'Crunchy seasoned injera bites for dipping or snacking.','Savory snacks','chips.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Injera Chips' OR image_url='chips.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Collard Greens',2.99,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Slow cook these greens with onion and garlic for gomen.','Greens','greens.webp',50,1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Collard Greens' OR image_url='greens.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Red Onions',2.99,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Chop finely and cook slowly to start a rich stew.','Vegetables','onions.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Red Onions' OR image_url='onions.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Green Jalapeños',1.99,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Slice into tomato salad or serve alongside a plate of tibs.','Vegetables','peppers.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Green Jalapeños' OR image_url='peppers.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Garlic',1.79,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Aromatic garlic bulbs for lentils, greens and stews.','Vegetables','garlic.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Garlic' OR image_url='garlic.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Ginger',2.49,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Grate into tea or mince with garlic to season a stew.','Vegetables','ginger.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Ginger' OR image_url='ginger.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Plum Tomatoes',3.49,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Firm red tomatoes for a fresh timatim salad.','Vegetables','tomatoes.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Plum Tomatoes' OR image_url='tomatoes.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Organic Carrots',2.79,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Sweet carrots for atakilt wat with cabbage and potatoes.','Vegetables','carrots.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Organic Carrots' OR image_url='carrots.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Avocados',6.99,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'Blend ripe avocado with a squeeze of lime for a creamy drink.','Fruit','avocado.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Avocados' OR image_url='avocado.webp');
INSERT INTO products (name,price,category_id,description,subcategory,image_url,stock,featured)
SELECT 'Fresh Limes',2.49,(SELECT MIN(category_id) FROM categories WHERE name='Fresh Produce'),'A bright finish for lentil salads, tea and fresh juices.','Fruit','limes.webp',50,0
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM products WHERE name='Fresh Limes' OR image_url='limes.webp');
COMMIT;
