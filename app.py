from flask import Flask, request, jsonify, send_from_directory, Response
from flask_cors import CORS
import os
import json
from datetime import datetime
from PIL import Image
from werkzeug.utils import secure_filename
import uuid
import pandas as pd
from fpdf import FPDF
import io

app = Flask(__name__)
CORS(app)

UPLOAD_FOLDER = 'uploads'
MEDIA_DB = 'media_db.json'
STUDENTS_DB = 'students_db.json'
ALLOWED_EXTENSIONS = {'png', 'jpg', 'jpeg', 'gif', 'webp', 'pdf', 'mp4', 'webm'}

if not os.path.exists(UPLOAD_FOLDER):
    os.makedirs(UPLOAD_FOLDER)

# Database Handlers
def load_db(filename):
    if os.path.exists(filename):
        with open(filename, 'r') as f:
            return json.load(f)
    return []

def save_db(data, filename):
    with open(filename, 'w') as f:
        json.dump(data, f, indent=4)

def allowed_file(filename):
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in ALLOWED_EXTENSIONS

def get_file_metadata(file_path):
    size = os.path.getsize(file_path)
    metadata = {"size": size, "dimensions": None}
    try:
        with Image.open(file_path) as img:
            metadata["dimensions"] = f"{img.width}x{img.height}"
    except:
        pass
    return metadata

# --- Media Endpoints ---
@app.route('/api/media', methods=['GET'])
def get_media():
    return jsonify(load_db(MEDIA_DB))

@app.route('/api/media/upload', methods=['POST'])
def upload_file():
    if 'file' not in request.files:
        return jsonify({"error": "No file part"}), 400
    file = request.files['file']
    if file.filename == '':
        return jsonify({"error": "No selected file"}), 400
    
    if file and allowed_file(file.filename):
        original_filename = secure_filename(file.filename)
        file_ext = original_filename.rsplit('.', 1)[1].lower()
        file_id = str(uuid.uuid4())
        unique_filename = f"{file_id}_{original_filename}"
        file_path = os.path.join(UPLOAD_FOLDER, unique_filename)
        file.save(file_path)
        
        metadata = get_file_metadata(file_path)
        asset_type = 'image' if file_ext in {'png', 'jpg', 'jpeg', 'gif', 'webp'} else 'document' if file_ext == 'pdf' else 'video'
        
        thumb_filename = None
        webp_filename = None
        if asset_type == 'image':
            try:
                with Image.open(file_path) as img:
                    webp_filename = f"{file_id}.webp"
                    webp_path = os.path.join(UPLOAD_FOLDER, webp_filename)
                    img.save(webp_path, 'WEBP', quality=80)
                    img.thumbnail((150, 150))
                    thumb_filename = f"thumb_{file_id}.jpg"
                    thumb_path = os.path.join(UPLOAD_FOLDER, thumb_filename)
                    img.convert('RGB').save(thumb_path, 'JPEG')
            except Exception as e:
                print(f"Optimization error: {e}")

        new_asset = {
            "id": file_id,
            "filename": original_filename,
            "url": f"/uploads/{unique_filename}",
            "webp_url": f"/uploads/{webp_filename}" if webp_filename else None,
            "thumb_url": f"/uploads/{thumb_filename}" if thumb_filename else None,
            "type": asset_type,
            "extension": file_ext,
            "size": metadata["size"],
            "dimensions": metadata["dimensions"],
            "upload_date": datetime.now().isoformat(),
            "status": "Unused"
        }
        db = load_db(MEDIA_DB)
        db.append(new_asset)
        save_db(db, MEDIA_DB)
        return jsonify(new_asset), 201

@app.route('/api/media/bulk', methods=['DELETE'])
def bulk_delete():
    ids = request.json.get('ids', [])
    db = load_db(MEDIA_DB)
    new_db = []
    for asset in db:
        if asset['id'] in ids:
            for key in ['url', 'webp_url', 'thumb_url']:
                if asset.get(key):
                    file_path = os.path.join(UPLOAD_FOLDER, asset[key].split('/')[-1])
                    if os.path.exists(file_path):
                        os.remove(file_path)
        else:
            new_db.append(asset)
    save_db(new_db, MEDIA_DB)
    return jsonify({"message": f"Deleted {len(ids)} assets"}), 200

# --- Student CRUD Endpoints ---
@app.route('/api/students', methods=['GET'])
def get_students():
    return jsonify(load_db(STUDENTS_DB))

@app.route('/api/students', methods=['POST'])
def add_student():
    data = request.json
    db = load_db(STUDENTS_DB)
    data['id'] = int(datetime.now().timestamp() * 1000)
    data['updated_at'] = datetime.now().isoformat()
    db.append(data)
    save_db(db, STUDENTS_DB)
    return jsonify(data), 201

@app.route('/api/students/<int:id>', methods=['PUT'])
def update_student(id):
    data = request.json
    db = load_db(STUDENTS_DB)
    for i, s in enumerate(db):
        if s['id'] == id:
            db[i].update(data)
            db[i]['updated_at'] = datetime.now().isoformat()
            save_db(db, STUDENTS_DB)
            return jsonify(db[i]), 200
    return jsonify({"error": "Student not found"}), 404

@app.route('/api/students/<int:id>', methods=['DELETE'])
def delete_student(id):
    db = load_db(STUDENTS_DB)
    new_db = [s for s in db if s['id'] != id]
    if len(new_db) == len(db):
        return jsonify({"error": "Student not found"}), 404
    save_db(new_db, STUDENTS_DB)
    return jsonify({"message": "Student deleted"}), 200

# --- Analytics Endpoints ---
@app.route('/api/analytics/summary', methods=['GET'])
def get_summary():
    students = load_db(STUDENTS_DB)
    depts = set(s.get('department') for s in students if s.get('department'))
    active = len([s for s in students if s.get('status') == 'Active'])
    inactive = len([s for s in students if s.get('status') == 'Inactive'])
    return jsonify({
        "totalStudents": len(students),
        "totalDepartments": len(depts),
        "active": active,
        "inactive": inactive
    })

@app.route('/api/analytics/recent-activity', methods=['GET'])
def get_activity():
    students = load_db(STUDENTS_DB)
    sorted_students = sorted(students, key=lambda x: x.get('updated_at', ''), reverse=True)
    return jsonify(sorted_students[:5])

# --- Export Endpoints ---
@app.route('/api/export/csv', methods=['GET'])
def export_csv():
    students = load_db(STUDENTS_DB)
    df = pd.DataFrame(students)
    output = io.StringIO()
    df.to_csv(output, index=False)
    return Response(
        output.getvalue(),
        mimetype="text/csv",
        headers={"Content-disposition": "attachment; filename=students_report.csv"}
    )

@app.route('/api/export/pdf', methods=['GET'])
def export_pdf():
    students = load_db(STUDENTS_DB)
    pdf = FPDF()
    pdf.add_page()
    pdf.set_font("Arial", 'B', 16)
    pdf.cell(200, 10, txt="Student Record Management System - Report", ln=True, align='C')
    pdf.ln(10)
    
    pdf.set_font("Arial", 'B', 10)
    pdf.cell(30, 10, "Roll No", 1)
    pdf.cell(60, 10, "Name", 1)
    pdf.cell(50, 10, "Department", 1)
    pdf.cell(40, 10, "Status", 1)
    pdf.ln()
    
    pdf.set_font("Arial", '', 10)
    for s in students:
        pdf.cell(30, 10, str(s.get('rollNo', '')), 1)
        pdf.cell(60, 10, str(s.get('name', '')), 1)
        pdf.cell(50, 10, str(s.get('department', '')), 1)
        pdf.cell(40, 10, str(s.get('status', 'Active')), 1)
        pdf.ln()
        
    return Response(
        pdf.output(dest='S').encode('latin-1'),
        mimetype="application/pdf",
        headers={"Content-disposition": "attachment; filename=students_report.pdf"}
    )

@app.route('/uploads/<path:filename>')
def serve_uploads(filename):
    return send_from_directory(UPLOAD_FOLDER, filename)

if __name__ == '__main__':
    app.run(port=5000, debug=True)
