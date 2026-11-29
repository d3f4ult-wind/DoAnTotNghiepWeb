import random, sys
random.seed(2026)
cats = ["Điện nước","Lọc nước","Bếp từ","Điện lạnh","Điện gia dụng","Thiết bị vệ sinh","Gạch ốp lát"]
sups = [("NPP Điện nước A (demo)","0901000001","Hà Nội"),("NPP Thiết bị vệ sinh B (demo)","0901000002","Hà Nội"),
        ("NPP Gạch ốp lát C (demo)","0901000003","Hưng Yên"),("NPP Điện máy D (demo)","0901000004","Hà Nội"),
        ("NPP Lọc nước E (demo)","0901000005","Bắc Ninh")]
# (tên, nhóm idx, npp idx, đvt, giá bán, tồn, ngưỡng)
P = [
 ("Ống nhựa PPR D20 (4m)",0,0,"cây",45000,120,20),("Ống nhựa PPR D25 (4m)",0,0,"cây",62000,80,20),
 ("Ống PVC D90 (4m)",0,0,"cây",155000,40,10),("Co PPR D20",0,0,"cái",3000,500,100),
 ("Tê PPR D25",0,0,"cái",5000,300,80),("Van khoá PPR D20",0,0,"cái",48000,60,15),
 ("Dây điện đôi 2x1.5 (cuộn 100m)",0,0,"cuộn",650000,15,5),("Dây điện đơn 2.5 (cuộn 100m)",0,0,"cuộn",820000,10,4),
 ("Ổ cắm đôi âm tường",0,0,"cái",65000,70,15),("Công tắc đơn",0,0,"cái",35000,90,20),
 ("Aptomat 1 pha 32A",0,0,"cái",125000,25,8),("Băng keo điện",0,0,"cuộn",8000,200,50),
 ("Máy lọc nước RO 9 lõi",1,4,"bộ",5900000,6,2),("Máy lọc nước RO 10 lõi tủ đứng",1,4,"bộ",7500000,3,2),
 ("Lõi lọc số 1 PP 5 micron",1,4,"cái",45000,80,20),("Lõi lọc số 2 than hoạt tính",1,4,"cái",65000,60,20),
 ("Màng RO 100GPD",1,4,"cái",650000,12,4),
 ("Bếp từ đôi âm kính",2,3,"cái",6500000,5,2),("Bếp từ đơn",2,3,"cái",1250000,8,3),
 ("Bếp điện từ hồng ngoại đôi",2,3,"cái",7200000,2,2),("Nồi lẩu inox dùng bếp từ",2,3,"cái",320000,15,5),
 ("Điều hoà 9000BTU inverter",3,3,"bộ",8900000,4,2),("Điều hoà 12000BTU inverter",3,3,"bộ",11500000,3,2),
 ("Bình nóng lạnh 20L",3,3,"cái",2650000,7,3),("Bình nóng lạnh 30L",3,3,"cái",3100000,0,2),
 ("Quạt trần 5 cánh",3,3,"cái",1450000,6,2),
 ("Nồi cơm điện 1.8L",4,3,"cái",890000,12,4),("Ấm siêu tốc 1.7L",4,3,"cái",320000,20,5),
 ("Quạt đứng",4,3,"cái",650000,10,4),("Bàn là hơi nước",4,3,"cái",450000,9,3),
 ("Máy xay sinh tố",4,3,"cái",750000,1,3),("Đèn LED tuýp 1m2",4,0,"bộ",95000,60,15),
 ("Bồn cầu 1 khối",5,1,"bộ",3800000,8,3),("Bồn cầu 2 khối",5,1,"bộ",2200000,10,3),
 ("Chậu rửa mặt treo tường",5,1,"cái",650000,12,4),("Vòi chậu nóng lạnh",5,1,"cái",850000,15,5),
 ("Sen tắm nóng lạnh",5,1,"bộ",1650000,9,3),("Gương phòng tắm 50x70",5,1,"cái",350000,14,4),
 ("Vòi xịt vệ sinh",5,1,"bộ",180000,30,10),("Bồn tiểu nam",5,1,"cái",1200000,4,2),
 ("Gạch lát nền 60x60 bóng kính",6,2,"thùng",320000,150,30),("Gạch lát nền 80x80 vân đá",6,2,"thùng",560000,90,20),
 ("Gạch ốp tường 30x60",6,2,"thùng",245000,110,30),("Gạch chống trơn 30x30",6,2,"thùng",180000,70,20),
 ("Gạch thẻ ốp trang trí",6,2,"m²",280000,45.5,10),("Keo dán gạch 25kg",6,2,"bao",150000,40,10),
 ("Keo chà ron 1kg",6,2,"gói",25000,100,30),
]
out=["-- DỮ LIỆU GIẢ LẬP – chỉ nạp với profile demo (CSDL qlbh_demo). KHÔNG dùng cho cửa hàng thật.",
     "-- Sinh bởi scripts/gen_demo_data.py",""]
out.append("INSERT INTO seller (name) VALUES ('Bố'), ('Mẹ'), ('Con gái');")
out.append("INSERT INTO category (name) VALUES " + ", ".join(f"('{c}')" for c in cats) + ";")
out.append("INSERT INTO supplier (name, phone, address) VALUES " + ", ".join(f"('{n}', '{p}', '{a}')" for n,p,a in sups) + ";")
out.append("")
rows=[]; mv=[]
for i,(n,c,s,u,price,stock,thr) in enumerate(P, start=1):
    cost = int(round(price*random.uniform(0.72,0.85)/1000)*1000)
    code = f"SP{i:03d}"
    rows.append(f"('{code}', '{n}', {c+1}, {s+1}, '{u}', {price}, {cost}, {stock}, {thr}, NOW(), NOW())")
    if stock>0:
        mv.append(f"({i}, 'OPENING', {stock}, {stock}, 'Tồn đầu kỳ (dữ liệu giả lập)', NOW())")
out.append("INSERT INTO product (code, name, category_id, supplier_id, unit, sale_price, cost_price, stock_qty, low_stock_threshold, created_at, updated_at) VALUES\n  " + ",\n  ".join(rows) + ";")
out.append("")
out.append("INSERT INTO stock_movement (product_id, movement_type, quantity_change, stock_after, note, created_at) VALUES\n  " + ",\n  ".join(mv) + ";")
out.append("")
out.append("-- TODO: thêm đơn bán mẫu trong 60 ngày gần nhất để demo báo cáo doanh thu / bán chạy / bán chậm.")
sys.stdout.write("\n".join(out)+"\n")
print(len(P), file=sys.stderr)
