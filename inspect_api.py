import requests, json

r = requests.get('https://www.googleapis.com/discovery/v1/apis/gamesConfiguration/v1configuration/rest')
doc = r.json()

def find_methods(obj, path=''):
    if isinstance(obj, dict):
        if 'httpMethod' in obj:
            has_upload = 'mediaUpload' in obj
            print(f"{path}: {obj['httpMethod']} /{obj.get('path','')}  upload={has_upload}")
        for k, v in obj.items():
            find_methods(v, path + '.' + k)

find_methods(doc.get('resources', {}))
print()
print('rootUrl:', doc.get('rootUrl'))
print('servicePath:', doc.get('servicePath'))
print('baseUrl:', doc.get('baseUrl'))
