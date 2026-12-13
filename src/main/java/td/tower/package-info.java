/**
 * ป้อมป้องกัน: คลาสแม่ {@link td.tower.Tower} ป้อมธาตุ {@link td.tower.ElementalTower} และป้อมทั้ง 7 ชนิด
 *
 * <p>{@link td.tower.Tower#update} กำหนดจังหวะการยิงเหมือนกันทุกป้อม (template method) ส่วน {@code attack} เป็น abstract
 * ให้ป้อมแต่ละชนิดทำต่างกัน ค่าของป้อมทุกชนิดเก็บไว้ใน {@link td.tower.TowerCatalog} และสร้างป้อมผ่าน {@link td.tower.TowerFactory}
 */
package td.tower;
